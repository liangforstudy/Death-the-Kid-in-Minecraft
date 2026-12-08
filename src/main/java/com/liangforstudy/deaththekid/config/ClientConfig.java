package com.liangforstudy.deaththekid.config;

/**
 * Each player's own visual options: {@code config/deaththekid-client.toml} (docs/spec.md, Phase C4).
 * The features reading them come later (HUD: Phase G, visuals: J, voice lines: K).
 */
public final class ClientConfig {
    public static final SettingList SETTINGS = new SettingList();

    public static final Setting<Boolean> CINEMATIC_MODE = SETTINGS.bool("visuals", "cinematicMode", false,
            "Cinematic Mode (false = Performance Mode). Used from Phase J.");
    public static final Setting<Boolean> CUSTOM_SKY = SETTINGS.bool("visuals", "customSky", true,
            "Soul Eater sky in the Overworld. Used from Phase J.");
    public static final Setting<Boolean> HUD_VISIBLE = SETTINGS.bool("hud", "hudVisible", true,
            "Show the mod's HUD. Used from Phase G.");
    public static final Setting<Double> HUD_SCALE = SETTINGS.decimal("hud", "hudScale", 1.0, 0.5, 3.0,
            "HUD size. Used from Phase G.");
    public static final Setting<Integer> HUD_OFFSET_X = SETTINGS.integer("hud", "hudOffsetX", 0, -1000, 1000,
            "Moves the HUD right (negative: left), in GUI pixels. Used from Phase G.");
    public static final Setting<Integer> HUD_OFFSET_Y = SETTINGS.integer("hud", "hudOffsetY", 0, -1000, 1000,
            "Moves the HUD down (negative: up), in GUI pixels. Used from Phase G.");
    public static final Setting<Boolean> VOICE_SUBTITLES = SETTINGS.bool("audio", "voiceSubtitlesInChat", true,
            "Show voice line subtitles in chat. Used from Phase K.");

    private ClientConfig() {}
}
