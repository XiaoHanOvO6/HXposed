package com.hxposed.ovo.hook

import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.callbacks.XC_LoadPackage

class MainHook : IXposedHookLoadPackage {
    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != "com.tencent.tim") return

        ChatAvatarHook.install(lpparam.classLoader)
        SettingEntryHook.install(lpparam.classLoader)
        StickerAsImageHook.install(lpparam.classLoader)
    }
}
