package dev.aether.launcher.data.datastore

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.google.protobuf.InvalidProtocolBufferException
import dev.aether.launcher.data.proto.BadgeStyleProto
import dev.aether.launcher.data.proto.DrawerLayoutProto
import dev.aether.launcher.data.proto.IconShapeProto
import dev.aether.launcher.data.proto.LauncherSettingsProto
import dev.aether.launcher.data.proto.PageTransitionProto
import dev.aether.launcher.data.proto.ThemeModeProto
import java.io.InputStream
import java.io.OutputStream

object SettingsSerializer : Serializer<LauncherSettingsProto> {
    override val defaultValue: LauncherSettingsProto = LauncherSettingsProto.newBuilder()
        .setHomeColumns(4)
        .setHomeRows(5)
        .setInfiniteScroll(true)
        .setPageTransition(PageTransitionProto.TRANSITION_SLIDE)
        .setShowHomeLabels(true)
        .setDockEnabled(true)
        .setDockColumns(4)
        .setDockPages(2)
        .setDockGlassEffect(true)
        .setDrawerLayout(DrawerLayoutProto.DRAWER_VERTICAL)
        .setDrawerColumns(4)
        .setDrawerFastScroll(true)
        .setDrawerFuzzySearch(true)
        .setIconShape(IconShapeProto.SHAPE_SQUIRCLE)
        .setIconSizeDp(56f)
        .setBadgeStyle(BadgeStyleProto.BADGE_COUNT)
        .setThemeMode(ThemeModeProto.THEME_SYSTEM)
        .setDynamicColor(true)
        .setAccentColorArgb(0xFF6750A4)
        .setHapticsEnabled(true)
        .setOnboardingComplete(false)
        .setActiveProfileId("default")
        .build()

    override suspend fun readFrom(input: InputStream): LauncherSettingsProto = try {
        LauncherSettingsProto.parseFrom(input)
    } catch (e: InvalidProtocolBufferException) {
        throw CorruptionException("Cannot read launcher_settings.proto", e)
    }

    override suspend fun writeTo(t: LauncherSettingsProto, output: OutputStream) {
        t.writeTo(output)
    }
}