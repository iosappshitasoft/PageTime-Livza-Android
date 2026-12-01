# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

-keep class io.antmedia.webrtcandroidframework.** { *; }
-keep class org.webrtc.** { *; }
-keep class com.squareup.wire.** { *; }
-keep class com.opensource.svgaplayer.proto.** { *; }
-keep class **.zego.**{*;}

-keep class com.cashgate.chobi.chobi.AlertBtmsheet { *; }

-keep class com.cashgate.chobi.Zego.pkbattle.dialogs.BtmsheetPkContributors {*;}

-keep class com.cashgate.chobi.chobi.profile.LoginBottomSheet { *; }

-keep class com.cashgate.chobi.Zego.pkbattle.dialogs.PkHostInviteBottomSheet { *;}

# Keep the class and its public constructors
-keep public class com.cashgate.chobi.chobi.profile.LoginBottomSheet {
    public <init>(...);
}

# If you want to keep all members (methods, fields, etc.)
-keepclassmembers class com.cashgate.chobi.chobi.profile.LoginBottomSheet {
    *;
}

# If it's a subclass of DialogFragment or Fragment (recommended for safety)
-keep class com.cashgate.chobi.chobi.profile.LoginBottomSheet extends androidx.fragment.app.DialogFragment

-keep class com.cashgate.chobi.Zego.pkbattle.dialogs.PkInviteAcceptDeclineBtmsheet { *; }

-keep class com.cashgate.chobi.Zego.pkbattle.dialogs.LiveViewersListBtmsheet { *; }

-keep class com.cashgate.chobi.chobi.profile.FragmentLevels { *; }