"""Python version of SoundJudge.kt, for measuring the speech model.

usage: python3 score.py MODEL_DIR CLIP.wav "TH R IY"     (16 kHz mono)
prints a margin for each sound (below -2.5 is "off"), the distance, and what was heard.
needs: pip install onnxruntime numpy soundfile kaldi-native-fbank
"""
import re, sys
import numpy as np, onnxruntime as ort, soundfile as sf, kaldi_native_fbank as k

V='AA AE AH AO EH IH IY UH UW ER EY OW AY'.split()
C='B CH D DH F G HH JH K L M N NG P R S SH T TH V W Y Z'.split()
def load(d):
    s=[ort.InferenceSession(f'{d}/{n}') for n in ('encoder.onnx','decoder.onnx','joiner.onnx')]
    return s,{l.split()[0]:int(l.split()[1]) for l in open(f'{d}/tokens.txt') if len(l.split())==2}
def feats(x):
    op=k.FbankOptions(); op.frame_opts.dither=0; op.frame_opts.snip_edges=False; op.frame_opts.samp_freq=16000; op.mel_opts.num_bins=80; op.mel_opts.high_freq=-400
    fb=k.OnlineFbank(op); fb.accept_waveform(16000,x.tolist()); fb.input_finished()
    return np.stack([fb.get_frame(i) for i in range(fb.num_frames_ready)])
class Sc:
    def __init__(s,F):
        (enc,s.dec,s.joi),s.tok=NN
        st={i.name:np.zeros([1 if isinstance(d,str) else d for d in i.shape],np.int64 if 'int64' in i.type else np.float32) for i in enc.get_inputs()[1:]}
        o=[]
        for a in range(0,len(F)-44,32):
            r=enc.run(None,{'x':F[None,a:a+45],**st}); o.append(r[0][0]); st={k:r[1+j] for j,k in enumerate(st)}
        s.E=np.concatenate(o); s.T=len(s.E); s.c={}
        s.ids=lambda p:[s.tok[q+n] for q in p.split('|') for n in ('012' if q in V or q=='UH' else ('',))]
        s.en=[s.tok[p+n] for p in V+['UH'] for n in '012']+[s.tok[p] for p in C]
    def lp(s,ctx):
        if ctx not in s.c:
            d=s.dec.run(None,{'y':np.array([ctx],np.int64)})[0]
            l=s.joi.run(None,{'encoder_out':s.E,'decoder_out':np.repeat(d,s.T,0)})[0]
            s.c[ctx]=l-np.logaddexp.reduce(l,axis=1,keepdims=True)
        return s.c[ctx]
    def ll(s,seq):
        ctx=(0,0); L=s.lp(ctx); al=np.concatenate([[0],np.cumsum(L[:,0])])
        for p in seq:
            I=s.ids(p); em=np.logaddexp.reduce(L[:,I],axis=1)
            ctx=(ctx[1],I[1] if len(I)>1 else I[0]); L=s.lp(ctx); n=np.full(s.T+1,-1e9)
            for t in range(s.T): n[t+1]=np.logaddexp(n[t]+L[t,0],al[t]+em[t])
            al=n
        return al[-1]
    def greedy(s):
        ctx=(0,0); out=[]
        inv={v:k for k,v in s.tok.items()}
        for t in range(s.T):
            r=s.lp(ctx)[t]; b=max(s.en,key=lambda i:r[i])
            if r[b]>r[0]: out.append(re.sub(r'\d','',inv[b])); ctx=(ctx[1],b)
        return out
def score(x,target,warps=(1.0,.85)):
    subs=[[tuple(target)]]
    for i,p in enumerate(target):
        ps=p.split('|'); c=[tuple(target[:i]+[q]+target[i+1:]) for q in (V if ps[0] in V else C) if q not in ps]
        if len(target)>1:c.append(tuple(target[:i]+target[i+1:]))
        subs.append(c)
    A=None;heard=[];fr=[]
    for w in warps:
        n=int(len(x)/w); y=np.interp(np.arange(n)*w,np.arange(len(x)),x).astype('f')
        s=Sc(feats(y)); a=[np.array([s.ll(c) for c in g]) for g in subs]
        h=s.greedy(); heard.append(h); fr.append(s.ll(h))
        A=a if A is None else [np.maximum(p,q) for p,q in zip(A,a)]
    t=A[0][0]; j=int(np.argmax(fr))
    return [float(t-a.max()) for a in A[1:]], float(max(fr)-t), ' '.join(heard[j]), [subs[i+1][int(a.argmax())] for i,a in enumerate(A[1:])]
def pad(x):
    x=x/(abs(x).max()+1e-6)*.7
    return np.concatenate([np.zeros(4800,'f'),x,np.zeros(12800,'f')])+np.random.RandomState(0).randn(len(x)+17600).astype('f')*3e-4

if __name__=='__main__':
    NN=load(sys.argv[1])
    x,sr=sf.read(sys.argv[2],dtype='float32'); assert sr==16000
    print(score(pad(x),sys.argv[3].split()))
