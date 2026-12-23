# Firestore Model Classes (CardEntity, TransactionEntity)
-keepclassmembers class com.example.leobank.data.model.** {
    <fields>;
    <methods>;
}
-keep class com.example.leobank.data.model.** { *; }

#Remote ( Invest )
-keepclassmembers class com.example.leobank.data.remote.dto.** {
    <fields>;
    <methods>;
}
-keep class com.example.leobank.data.remote.dto.** { *; }


# Keep Firestore PropertyName getter/setter annotations, gson annotations, and inner classes
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepattributes com.google.gson.annotations.SerializedName
-keepattributes com.google.gson.annotations.Expose
