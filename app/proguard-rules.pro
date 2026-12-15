# PromptForge ProGuard/R8 rules.
# Keep this file even while minification is disabled: it documents the
# reflection-sensitive edges should R8 be enabled later.

# ViewModel subclasses are instantiated by reflection through the default
# AndroidViewModel factory used by androidx.lifecycle.viewmodel.compose.
-keep class com.antigem.promptforge.ui.PromptViewModel { <init>(android.app.Application); }

# Kotlin metadata is not needed at runtime, but keeping it makes crash
# reports readable.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
