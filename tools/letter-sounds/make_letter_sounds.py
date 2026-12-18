"""Make the 26 letter-sound clips (res/raw/snd_<letter>.ogg).

Text-to-speech can't say a pure letter sound: asked for "s" it says "ess".
So each sound is cut out of a word or syllable that the Kokoro voice
(Apache-2.0, British English) says well, at the point where that sound is,
then lengthened where phonics holds it ("sss", "mmm") and tidied.
See README.md in this folder for how each sound is made and checked.

usage: python3 make_letter_sounds.py MODEL_DIR OUT_DIR [VOICE]
"""
import sys, os, json, shutil, numpy as np, soundfile as sf, librosa, scipy.signal as ss
from kokoro_onnx import Kokoro
MODELS=sys.argv[1]; OUT=sys.argv[2]; VOICE=sys.argv[3] if len(sys.argv)>3 else 'bf_emma'
k=Kokoro(os.path.join(MODELS,'kokoro-v1.0.onnx'),os.path.join(MODELS,'voices-v1.0.bin'))
SR=24000; HOP=120  # 5 ms
def synth(ph, speed):
    a,sr=k.create(ph,VOICE,speed=speed,lang='en-gb',is_phonemes=True); assert sr==SR; return a.astype(np.float64)
def bands(y):
    S=np.abs(librosa.stft(y,n_fft=480,hop_length=HOP))**2; f=librosa.fft_frequencies(sr=SR,n_fft=480)
    b=lambda a,c:10*np.log10(S[(f>=a)&(f<c)].sum(0)+1e-12)
    lo,mid,hi=b(80,900),b(900,3500),b(3500,12000); ref=max(lo.max(),mid.max(),hi.max())
    tot=10*np.log10(S.sum(0)+1e-12)-ref
    return lo-ref,mid-ref,hi-ref,tot
def runs(mask):
    r=[];s=None
    for i,m in enumerate(list(mask)+[False]):
        if m and s is None: s=i
        if not m and s is not None: r.append((s,i)); s=None
    return r
def longest(mask, w0, w1):
    m=np.zeros(len(mask),bool); m[w0:w1]=mask[w0:w1]
    r=max(runs(m), key=lambda x:x[1]-x[0]); return r
t2f=lambda t:int(t*SR/HOP); f2s=lambda i:i*HOP
def wsola(x, target_len, win=480):
    """Waveform-similarity overlap-add time stretch to target_len samples."""
    hop_out=win//2; n_out=int(np.ceil(target_len/hop_out))+2
    alpha=(len(x)-win)/max(1,(n_out*hop_out-win)); tol=240
    w=np.hanning(win); out=np.zeros(n_out*hop_out+win); norm=np.zeros_like(out)
    prev=None
    for j in range(n_out):
        center=int(j*hop_out*alpha)
        lo=max(0,center-tol); hi=min(len(x)-win,center+tol)
        if hi<lo: lo=hi=max(0,min(len(x)-win,center))
        if prev is None: best=min(max(0,center),len(x)-win)
        else:
            nat=prev+hop_out
            seg=x[lo:hi+win]
            if nat+win<=len(x):
                tmpl=x[nat:nat+win]; c=np.correlate(seg,tmpl,'valid'); best=lo+int(np.argmax(c))
            else: best=lo
        out[j*hop_out:j*hop_out+win]+=x[best:best+win]*w; norm[j*hop_out:j*hop_out+win]+=w
        prev=best
    out=out/np.maximum(norm,1e-3); return out[:target_len]
def noise_extend(x, target_len, grain=960, seed=3):
    """Lengthen a noise sound (s, f) by overlap-adding grains taken from random
    places, so no stretch of it repeats in a pattern the ear can hear."""
    rng=np.random.default_rng(seed); hop=grain//2; w=np.hanning(grain)
    out=np.zeros(target_len+grain); norm=np.zeros_like(out)
    for j in range(0,target_len,hop):
        st=rng.integers(0,len(x)-grain); out[j:j+grain]+=x[st:st+grain]*w; norm[j:j+grain]+=w**2
    return (out/np.sqrt(np.maximum(norm,1e-3)))[:target_len]
def fade(y, fin, fout):
    y=y.copy(); a=int(fin*SR); b=int(fout*SR)
    if a: y[:a]*=np.sin(np.linspace(0,np.pi/2,a))**2
    if b: y[-b:]*=np.cos(np.linspace(0,np.pi/2,b))**2
    return y
def finish(y, fin, fout, rms_db):
    y=fade(y,fin,fout)
    r=np.sqrt(np.mean(y[np.abs(y)>np.abs(y).max()*0.05]**2)); y=y*10**(rms_db/20)/r
    pk=np.abs(y).max()
    if pk>0.89: y*=0.89/pk
    return np.concatenate([np.zeros(int(0.02*SR)),y,np.zeros(int(0.10*SR))])
log={}
def save(name,y,meta):
    sf.write(f'{OUT}/{name}.wav',y,SR,subtype='PCM_16'); log[name]=meta
W=(t2f(0.25),t2f(0.6))
def synth_text(t, speed):
    a,sr=k.create(t,VOICE,speed=speed,lang='en-gb'); assert sr==SR; return a.astype(np.float64)
# The voice puts a short murmur before a vowel that starts an utterance, so
# vowels come from inside words, never from a bare vowel.
# --- vowels: from real words with a voiceless stop each side ("pat"), from
# 30 ms after voicing starts (past the p) to the closure of the final t.
for L,word in dict(a='pat',e='pet',i='pit',o='pot',u='cut').items():
    y=synth_text(word,0.85); lo,mid,hi,tot=bands(y)
    s,e=longest(lo>-15,0,len(lo)); a=f2s(s)+int(0.03*SR); b=f2s(e)-int(0.012*SR)
    seg=y[a:b]; seg=wsola(seg,int(0.34*SR)) if len(seg)<0.34*SR else seg
    print(L,word,'vowel',round(a/SR,3),round(b/SR,3),flush=True)
    save(L,finish(seg,0.02,0.07,-17),dict(carrier=word,cut=[a/SR,b/SR]))
# --- fricatives s f: stressed onset of "ʌˈCʌ", unvoiced stretch
for L,ph in dict(s='s',f='f').items():
    car=f'ʌˈ{ph}ʌ'; y=synth(car,0.85); lo,mid,hi,tot=bands(y)
    s,e=longest(lo<-25,*W); a=f2s(s)+int(0.015*SR); b=f2s(e)-int(0.015*SR)
    seg=noise_extend(y[a:b],int(0.55*SR))
    save(L,finish(seg,0.05,0.08,-20 if L=='s' else -22),dict(carrier=car,cut=[a/SR,b/SR]))
# --- m n l r: from real words where they are long and steady:
# final m, n before the pause ("hum", "sun"); l, r between vowels ("a lamp", "a ring").
for L,(word,w0,w1,drop) in dict(m=('hum',0.25,0.7,8),n=('sun',0.3,0.7,8),l=('a lamp',0.15,0.42,6),r=('a ring',0.15,0.42,6)).items():
    y=synth_text(word,0.85); lo,mid,hi,tot=bands(y); Wc=(t2f(w0),t2f(w1))
    vm=np.percentile(mid[Wc[0]:Wc[1]],90)
    s,e=longest((mid<vm-drop)&(lo>-25),*Wc); a=f2s(s)+int(0.012*SR); b=f2s(e)-int(0.012*SR)
    print(L,word,'core',round(a/SR,3),round(b/SR,3),flush=True)
    seg=wsola(y[a:b],int(0.5*SR))
    # these sounds carry almost nothing above 5 kHz; cut the voice's hiss there
    seg=ss.sosfiltfilt(ss.butter(6,5000,'low',fs=SR,output='sos'),seg)
    save(L,finish(seg,0.04,0.08,-17),dict(carrier=word,cut=[a/SR,b/SR]))
# --- stops (and j, qu): from the stressed onset of "ʌˈCʌ", starting at the
# burst after the closure. t p k end where voicing starts (no "uh");
# b d g j keep 50 ms of the vowel, since a voiced stop can't be heard without one.
for L,ph in dict(t='t',p='p',k='k',b='b',d='d',g='ɡ',j='dʒ',q='kw').items():
    car=f'ʌˈ{ph}ʌ'; y=synth(car,0.85); lo,mid,hi,tot=bands(y)
    m=np.zeros(len(tot),bool); m[W[0]:W[1]]=((mid<-33)&(hi<-30))[W[0]:W[1]]
    cands=[r for r in runs(m) if r[1]-r[0]>=3 and any(lo[r[1]:r[1]+30]>-12)]
    cs,ce=max(cands,key=lambda r:r[1]-r[0])   # closure silence before the vowel
    burst=ce                              # first frame after the closure
    v=burst+next(i for i in range(len(lo)-burst) if lo[burst+i]>-12)  # vowel onset
    a=f2s(burst)-int(0.004*SR)
    if L in 'tpk': b=f2s(v)-int(0.005*SR); fo=0.015
    elif L=='q': b=f2s(v)+int(0.03*SR); fo=0.03   # "kw": keep the w, only a touch of vowel
    else: b=f2s(v)+int(0.05*SR); fo=0.035
    save(L,finish(y[a:b],0.002,fo,-20),dict(carrier=car,cut=[a/SR,b/SR],closure=[f2s(cs)/SR,f2s(ce)/SR]))
# --- v z: voiced fricatives. This voice says them with almost no voicing
# (they come out close to f and s), but children are taught a buzzing "zzz"
# and "vvv". So: the voice's own frication, lengthened, plus a voice bar
# (the m murmur below 400 Hz, same voice and pitch), with the noise pulsed
# at the pitch rate the way it is in real voiced fricatives.
y=synth_text('hum',0.85); lo,mid,hi,tot=bands(y); Wc=(t2f(0.25),t2f(0.7))
vm=np.percentile(mid[Wc[0]:Wc[1]],90); s_,e_=longest((mid<vm-8)&(lo>-25),*Wc)
murmur=wsola(y[f2s(s_)+int(0.012*SR):f2s(e_)-int(0.012*SR)],int(0.5*SR))
bar=ss.sosfiltfilt(ss.butter(4,400,'low',fs=SR,output='sos'),murmur)
ph=np.maximum(ss.sosfiltfilt(ss.butter(2,[120,320],'band',fs=SR,output='sos'),murmur),0)
ph=ph/(np.percentile(ph,99)+1e-9)
for L,ph_ in dict(v='v',z='z').items():
    car=f'ʌˈ{ph_}ʌ'; y=synth(car,0.85); lo,mid,hi,tot=bands(y)
    vm=np.percentile(mid[W[0]:W[1]],90)
    s_,e_=longest((mid<vm-8)&(tot>-40)&(hi>-30),*W); a=f2s(s_)+int(0.012*SR); b=f2s(e_)-int(0.012*SR)
    print(L,car,'frication',round(a/SR,3),round(b/SR,3),flush=True)
    fr=noise_extend(ss.sosfiltfilt(ss.butter(4,1500,'high',fs=SR,output='sos'),y[a:b]),int(0.5*SR))
    fr=fr*(0.55+0.45*np.clip(ph,0,1))
    rf=np.sqrt(np.mean(fr**2)); rb=np.sqrt(np.mean(bar**2))
    mix=fr/rf + bar/rb*(1.15 if L=='z' else 1.2)
    save(L,finish(mix,0.04,0.08,-19),dict(carrier=car,cut=[a/SR,b/SR],note='frication + voice bar from hum'))
# --- w y: glides. A held "www" turns into "oo", so the clip is the glide plus
# the first 40 ms of the vowel, as phonics teachers say it ("wuh" kept short).
for L,ph in dict(w='w',y='j').items():
    car=f'ʌˈ{ph}ʌ'; y=synth(car,0.85); lo,mid,hi,tot=bands(y)
    vm=np.percentile(mid[W[0]:W[1]],90)
    s_,e_=longest((mid<vm-8)&(lo>-25),*W)
    v=e_+next(i for i in range(len(mid)-e_) if mid[e_+i]>vm-6)
    a=f2s(s_); b=f2s(v)+int(0.04*SR)
    print(L,car,'glide',round(a/SR,3),round(b/SR,3),flush=True)
    save(L,finish(y[a:b],0.02,0.04,-18),dict(carrier=car,cut=[a/SR,b/SR]))
# --- p: the medial p above is a click of 20 ms, too faint for a child to
# hear. A p released at the end of "up" carries more breath, so use that:
# the burst and the following 55 ms of aspiration.
y=synth('ˈʌp',0.85); lo,mid,hi,tot=bands(y)
m_=((mid<-40)&(hi<-40)); cs,ce=max([r for r in runs(m_) if r[0]>t2f(0.2) and r[1]-r[0]>=3 and any(hi[r[1]:r[1]+10]>-30)],key=lambda r:r[1]-r[0])
a=f2s(ce)-int(0.004*SR); b=a+int(0.06*SR)
print('p ˈʌp',round(a/SR,3),round(b/SR,3),flush=True)
save('p',finish(y[a:b],0.002,0.025,-20),dict(carrier='ˈʌp',cut=[a/SR,b/SR]))
# --- x: /ks/ from the end of "ox", from the k burst to the end of the s
y=synth('ˈɒks',0.85); lo,mid,hi,tot=bands(y)
m_=((mid<-40)&(hi<-40)); cs,ce=max([r for r in runs(m_) if r[0]>t2f(0.2) and r[1]-r[0]>=4 and any(hi[r[1]:r[1]+20]>-20)],key=lambda r:r[1]-r[0])
end=max(i for i in range(ce,len(tot)) if hi[i]>-30)
a=f2s(ce)-int(0.004*SR); b=f2s(end)
print('x ˈɒks',round(a/SR,3),round(b/SR,3),flush=True)
save('x',finish(y[a:b],0.002,0.03,-20),dict(carrier='ˈɒks',cut=[a/SR,b/SR]))
# --- h: whispered vowel. /h/ is voiceless breath shaped by the next vowel,
# so excite the LPC envelope of the "ʌ" vowel (from "cut") with noise.
y=synth_text('cut',0.85); lo,mid,hi,tot=bands(y); s,e=longest(lo>-15,0,len(lo))
v=y[f2s(s)+int(0.04*SR):f2s(s)+int(0.12*SR)]
A=librosa.lpc(np.append(v[0],v[1:]-0.9*v[:-1]),order=24)
rng=np.random.default_rng(7); noise=rng.standard_normal(int(0.28*SR))
hh=ss.lfilter([1],A,noise); hh=ss.lfilter([1],[1,-0.6],hh)
env=np.concatenate([np.linspace(0,1,int(0.05*SR)),np.ones(int(0.13*SR)),np.linspace(1,0,int(0.10*SR))])
save('h',finish(hh*env,0.0,0.02,-26),dict(carrier='whispered ʌ (LPC of ˈʌt)'))
# c and k are the same sound
shutil.copy(f'{OUT}/k.wav',f'{OUT}/c.wav'); log['c']=dict(same_as='k')
json.dump(log,open(f'{OUT}/cuts.json','w'),indent=1)
for n,m in log.items(): print(n,m)
