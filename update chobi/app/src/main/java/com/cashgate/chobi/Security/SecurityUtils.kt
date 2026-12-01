package com.cashgate.chobi.Security

/*
┏━━━┓━━━━━━━━┏┓┏━┓━━━━━━┏┓━━━━━━━━
┃┏━┓┃━━━━━━━━┃┃┃┏┛━━━━━━┃┃━━━━━━━━
┃┃━┃┃┏━━┓┏━━┓┃┗┛┛━┏━━┓┏━┛┃┏━━┓┏━━┓
┃┗━┛┃┃┏┓┃┃┏┓┃┃┏┓┃━┃┏┓┃┃┏┓┃┃┏┓┃┃━━┫
┃┏━┓┃┃┗┛┃┃┗┛┃┃┃┃┗┓┃┗┛┃┃┗┛┃┃┃━┫┣━━┃
┗┛━┗┛┃┏━┛┃┏━┛┗┛┗━┛┗━━┛┗━━┛┗━━┛┗━━┛
━━━━━┃┃━━┃┃━━━━━━━━━━━━━━━━━━━━━━━
━━━━━┗┛━━┗┛━━━━━━━━━━━━━━━━━━━━━━━

 * Copyright © 2025 HitaSoft
 * All rights reserved.
 *
 * Created by Karthik Muru on 26/02/25.
 * cashgate-chobi-android project.
 */object SecurityUtils {

     init {
         try {
             System.loadLibrary("native-lib") // Remove "lib" prefix
         } catch (e: UnsatisfiedLinkError) {
             e.printStackTrace()
         }
     }

    external fun getApiKey():String
    external fun getApiSha256KeyDev():String
    external fun getApiSha256KeyLive():String
    external fun pusherDevKey():String
    external fun pusherLiveKey():String
    external fun zegoAppSign():String
    external fun zegoAppId():Long
}