# No reflection-based libraries are used; default rules are enough.
# kotlinx.serialization ships its own R8 rules; keep the content model names stable anyway.
-keep,includedescriptorclasses class com.jomenglish.app.data.**$$serializer { *; }
-keepclassmembers class com.jomenglish.app.data.** { *** Companion; }
# The speech library calls these classes from native code.
-keep class ai.onnxruntime.** { *; }
