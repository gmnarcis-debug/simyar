# ===== قوانین R8 / ProGuard برنامه‌ی سیمیار =====
# فایل پایه‌ی proguard-android-optimize.txt جداگانه اعمال می‌شود. کتابخانه‌های Room، Compose،
# Coroutines و Lifecycle قوانین مصرف‌کننده‌ی خودشان را دارند؛ در اینجا فقط موارد وابسته به
# reflection یا نام ثابت نگه داشته می‌شوند.

# ردیابی کرش (نام فایل‌ها بی‌معنا می‌شود ولی شماره خط می‌ماند)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ویژگی‌های لازم برای annotationها و generic ها
-keepattributes *Annotation*,InnerClasses,Signature,EnclosingMethod

# ---- پرداخت مایکت (واسط AIDL) ----
-keep class com.android.vending.billing.** { *; }

# ---- Room: پیاده‌سازی تولیدشده با نام کلاس پیدا می‌شود ----
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-dontwarn androidx.room.paging.**

# ---- ViewModel: ساخته‌شدن با reflection توسط کارخانه‌ی پیش‌فرض ----
-keep class * extends androidx.lifecycle.ViewModel { <init>(...); }
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel { <init>(android.app.Application); }

# ---- kotlinx.serialization (قوانین رسمی) ----
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.example.**$$serializer { *; }
-keepclassmembers class com.example.** { *** Companion; }
-keepclasseswithmembers class com.example.** { kotlinx.serialization.KSerializer serializer(...); }

# ---- Enumها: نام ثابت برای ذخیره/خواندن (valueOf و name) ----
-keepclassmembers enum com.example.** { *; }
