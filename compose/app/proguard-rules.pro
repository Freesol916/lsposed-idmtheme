# LSPosed 入口类由 META-INF/xposed/java_init.list 反射加载，必须保留
-keep class io.github.freesol916.idmtheme.IdmThemeModule { *; }
-keep class io.github.freesol916.idmtheme.** { *; }
-dontwarn io.github.libxposed.**
-dontwarn com.android.internal.**

# 编译用的 android.jar 是 API 32（Debian aapt2 的限制），COUI-Kit 引用了 API 33/34 才有的
# 图形类；运行时由库内部的版本判断保护，这里只抑制 R8 的缺失类告警。
-dontwarn android.graphics.Mesh
-dontwarn android.graphics.MeshSpecification
-dontwarn android.graphics.MeshSpecification$Attribute
-dontwarn android.graphics.MeshSpecification$Varying
-dontwarn android.graphics.RuntimeShader
