package com.seba.minimallauncher.data

import com.seba.minimallauncher.model.FolderConfig
import com.seba.minimallauncher.model.LauncherConfig

object DefaultConfig {
    const val FALLBACK_FOLDER_ID = "system_utils"

    fun create(): LauncherConfig = LauncherConfig(
        showMonochromeIcons = true,
        favorites = listOf(
            "com.whatsapp",
            "com.google.android.dialer",
            "com.android.camera",
            "co.com.bancolombia.personas.superapp",
            "com.android.chrome",
            "com.openai.chatgpt"
        ),
        hiddenPackages = listOf(
            "com.android.mms", // Mensajes (MIUI) - movido a Ocultas por solicitud
            "com.xiaomi.mipicks",
            "com.xiaomi.glgm",
            "com.miui.player",
            "com.miui.miservice",
            "com.mi.globalbrowser",
            "com.mi.global.bbs",
            "com.miui.huanji",
            "com.android.thememanager",
            "com.xiaomi.calendar",
            "com.google.android.apps.magazines",
            "com.touchtype.swiftkey",
            "com.android.providers.downloads.ui",
            "com.google.android.apps.setupwizard.searchselector"
        ),
        folders = listOf(
            FolderConfig(
                id = "banking",
                name = "Bancos y Finanzas",
                packages = listOf(
                    "co.com.bancolombia.personas.superapp",
                    "com.nequi.MobileApp",
                    "com.davivienda.daviplataapp",
                    "com.nu.production",
                    "co.com.lulobank.production",
                    "co.pibank.customers",
                    "com.grupoavalav1.bancamovil",
                    "com.grupoavaloc1.bancamovil",
                    "eu.netinfo.colpatria.system",
                    "com.ibm.fna.movil",
                    "com.global66.cards",
                    "com.mercadopago.wallet",
                    "com.google.android.apps.walletnfcrel",
                    "com.addimobile",
                    "com.visa.lac.benefits"
                )
            ),
            FolderConfig(
                id = "messaging",
                name = "Mensajería y Comunicación",
                packages = listOf(
                    "com.whatsapp",
                    "org.telegram.messenger",
                    "com.google.android.dialer",
                    "com.google.android.apps.messaging",
                    "com.google.android.contacts",
                    "com.google.android.gm",
                    "com.microsoft.office.outlook",
                    "com.truecaller",
                    "com.google.android.apps.tachyon"
                )
            ),
            FolderConfig(
                id = "social_media",
                name = "Redes y Contenido",
                packages = listOf(
                    "com.instagram.android",
                    "com.instagram.barcelona",
                    "com.facebook.katana",
                    "com.twitter.android",
                    "com.zhiliaoapp.musically",
                    "com.reddit.frontpage",
                    "com.pinterest",
                    "com.google.android.youtube",
                    "com.google.android.apps.youtube.music",
                    "com.spotify.music",
                    "com.amazon.mp3",
                    "com.netflix.mediaclient",
                    "com.amazon.avod.thirdpartyclient",
                    "com.disney.disneyplus",
                    "com.peacocktv.peacockandroid",
                    "com.lemon.lvoverseas",
                    "com.snowcorp.stickerly.android",
                    "com.scee.psxandroid",
                    "com.valvesoftware.android.steam.community",
                    "com.google.android.videos",
                    "com.google.android.music"
                )
            ),
            FolderConfig(
                id = "work_ai",
                name = "Trabajo, IA y Productividad",
                packages = listOf(
                    "com.openai.chatgpt",
                    "com.google.android.apps.bard",
                    "com.google.android.apps.antigravity",
                    "com.microsoft.teams",
                    "com.linkedin.android",
                    "com.google.android.apps.docs",
                    "com.google.android.apps.docs.editors.docs",
                    "com.google.android.apps.docs.editors.sheets",
                    "com.google.android.apps.docs.editors.slides",
                    "com.google.android.calendar",
                    "com.google.android.apps.tasks",
                    "com.google.android.apps.adwords",
                    "com.google.android.apps.authenticator2",
                    "com.azure.authenticator",
                    "com.anydesk.anydeskandroid",
                    "com.adobe.reader",
                    "com.intsig.camscanner",
                    "cn.wps.moffice_eng",
                    "cn.wps.xiaomi.abroad.lite",
                    "com.miui.notes",
                    "com.google.android.apps.translate",
                    "com.microsoft.translator",
                    "com.newgeneration.translator.speech.translate.languages.text.voice.translation"
                )
            ),
            FolderConfig(
                id = "travel",
                name = "Transporte y Viajes",
                packages = listOf(
                    "com.google.android.apps.maps",
                    "com.waze",
                    "com.didiglobal.passenger",
                    "com.yandex.yango",
                    "com.airbnb.android",
                    "com.booking",
                    "com.gm.despegar",
                    "net.skyscanner.android.main",
                    "com.priceline.android.negotiator",
                    "com.latam.xp",
                    "com.latam.pass",
                    "com.mobile.lifemiles",
                    "com.prioritypass3",
                    "com.loungekey.mastercard.android",
                    "com.dragonpass.en.latam"
                )
            ),
            FolderConfig(
                id = "shopping",
                name = "Compras y Domicilios",
                packages = listOf(
                    "com.grability.rappi",
                    "com.mercadolibre",
                    "com.amazon.mShop.android.shopping",
                    "com.alibaba.aliexpresshd",
                    "com.einnovation.temu",
                    "com.walmart.android",
                    "com.pricesmart.psmtmobileapp",
                    "com.jfr.homecenter.app",
                    "com.pco.app.cliente",
                    "com.cencosud.co.clientes",
                    "com.mcdo.mcdonalds",
                    "com.cheaf.app",
                    "com.dealseekorg.dealseek",
                    "com.mi.global.shop",
                    "com.samsung.ecomm.global.gbr",
                    "co.imagineapps.calypsoapp" // Calypso - movido aquí por solicitud
                )
            ),
            FolderConfig(
                id = "home_health",
                name = "Hogar, Wearables y Salud",
                packages = listOf(
                    "com.xiaomi.smarthome",
                    "com.xiaomi.wearable",
                    "com.xiaomi.hm.health",
                    "com.samsung.android.oneconnect",
                    "com.samsung.android.app.watchmanager",
                    "com.tuya.smart",
                    "com.google.android.apps.chromecast.app",
                    "com.chamberlain.myq.community",
                    "com.tange365.icam365",
                    "com.athletic.co",
                    "com.compensar.appsalud"
                )
            ),
            FolderConfig(
                id = FALLBACK_FOLDER_ID,
                name = "Sistema y Utilidades",
                packages = listOf(
                    "com.android.camera",
                    "com.miui.gallery",
                    "com.google.android.apps.photos",
                    "com.android.chrome",
                    "com.android.vending",
                    "com.android.settings",
                    "com.android.deskclock",
                    "com.miui.calculator",
                    "com.miui.weather2",
                    "com.miui.compass",
                    "com.xiaomi.scanner",
                    "com.android.soundrecorder",
                    "com.duokan.phone.remotecontroller",
                    "com.alphainventor.filemanager",
                    "com.google.android.apps.nbu.files",
                    "com.mi.android.globalFileexplorer",
                    "com.clarocolombia.miclaro",
                    "movistar.android.app",
                    "com.juvomobileinc.tigoshop.co",
                    "com.instantbits.cast.webvideo",
                    "com.grymala.aruler",
                    "com.gengcon.android.jccloudprinter",
                    "com.google.android.apps.adm",
                    "com.google.android.apps.subscriptions.red",
                    "com.miui.securitycenter",
                    "com.smart.trydow",
                    "com.xiaomi.midrop",
                    "com.google.android.googlequicksearchbox",
                    "com.google.android.apps.googleassistant",
                    "com.google.android.apps.safetyhub",
                    "com.miui.mediaeditor",
                    "com.miui.screenrecorder",
                    "com.miui.videoplayer"
                )
            )
        )
    )
}
