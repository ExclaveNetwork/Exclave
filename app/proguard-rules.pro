-repackageclasses ''

-keep class io.nekohasekai.sagernet.** { *; }
-keep class com.github.exclavenetwork.exclave.core.app.observatory.** { *; }

-dontobfuscate
-keepattributes SourceFile,LineNumberTable

-dontwarn java.beans.BeanInfo
-dontwarn java.beans.FeatureDescriptor
-dontwarn java.beans.IntrospectionException
-dontwarn java.beans.Introspector
-dontwarn java.beans.PropertyDescriptor
