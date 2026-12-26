package com.hxposed.ovo.hook

import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers

internal object StickerAsImageHook {
    fun install(classLoader: ClassLoader) {
        runCatching {
            XposedHelpers.findAndHookMethod(
                "com.tencent.qqnt.aio.adapter.api.impl.RichMediaBrowserApiImpl",
                classLoader,
                "checkIsFavPicAndShowPreview",
                "com.tencent.mobileqq.aio.msg.AIOMsgItem",
                "com.tencent.qqnt.kernel.nativeinterface.PicElement",
                "android.view.View",
                "java.util.List",
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        // 返回 false 让 TIM 继续执行自己的普通图片预览流程。
                        if (ChatFeature.STICKER_AS_IMAGE.isEnabled()) param.result = false
                    }
                }
            )
        }.onFailure { XposedBridge.log("[HXposed] 表情图片预览 Hook 失败: $it") }
    }
}
