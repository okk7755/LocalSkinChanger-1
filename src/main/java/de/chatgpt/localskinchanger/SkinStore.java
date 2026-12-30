package de.chatgpt.localskinchanger;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

public final class SkinStore {
    private static final Logger LOGGER = LoggerFactory.getLogger("LocalSkinChanger");
    private static final Pattern PLAYER_NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");
    private static final Path ROOT = FabricLoader.getInstance().getConfigDir().resolve("localskinchanger");
    private static final Path SKIN_DIR = ROOT.resolve("skins");
    private static final Path CONFIG_FILE = ROOT.resolve("skins.properties");
    private static final Properties ASSIGNMENTS = new Properties();
    private static final Map<String, Identifier> LOADED_TEXTURES = new ConcurrentHashMap<>();
    private static boolean initialized;

    private SkinStore() {}

    public static synchronized void initialize() {
        if (initialized) return;
        try {
            Files.createDirectories(SKIN_DIR);
            if (Files.exists(CONFIG_FILE)) {
                try (InputStream input = Files.newInputStream(CONFIG_FILE)) {
                    ASSIGNMENTS.load(input);
                }
            }
            initialized = true;
            LOGGER.info("Loaded {} local skin assignments", ASSIGNMENTS.size());
        } catch (IOException exception) {
            LOGGER.error("Could not initialize Local Skin Changer storage", exception);
        }
    }

    public static synchronized String assign(String rawPlayerName, Path sourcePng) throws IOException {
        initialize();
        String playerName = validatePlayerName(rawPlayerName);
        if (sourcePng == null || !Files.isRegularFile(sourcePng)) {
            throw new IOException("Die ausgewählte PNG-Datei wurde nicht gefunden.");
        }
        if (!sourcePng.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png")) {
            throw new IOException("Bitte wähle eine PNG-Datei aus.");
        }

        try (InputStream input = Files.newInputStream(sourcePng);
             NativeImage image = NativeImage.read(input)) {
            if (image.getWidth() != 64 || image.getHeight() != 64) {
                throw new IOException("Der Skin muss 64 x 64 Pixel groß sein.");
            }
        }

        String key = playerName.toLowerCase(Locale.ROOT);
        String fileName = key + ".png";
        Path destination = SKIN_DIR.resolve(fileName);
        if (!sourcePng.toAbsolutePath().normalize().equals(destination.toAbsolutePath().normalize())) {
            Files.copy(sourcePng, destination, StandardCopyOption.REPLACE_EXISTING);
        }

        ASSIGNMENTS.setProperty(key, fileName);
        saveProperties();
        LOADED_TEXTURES.remove(key);
        return playerName;
    }

    public static synchronized boolean remove(String rawPlayerName) throws IOException {
        initialize();
        String playerName = validatePlayerName(rawPlayerName);
        String key = playerName.toLowerCase(Locale.ROOT);
        String existing = (String) ASSIGNMENTS.remove(key);
        if (existing == null) return false;
        saveProperties();
        LOADED_TEXTURES.remove(key);
        return true;
    }

    public static synchronized Map<String, String> getAssignments() {
        initialize();
        Map<String, String> result = new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (String key : ASSIGNMENTS.stringPropertyNames()) {
            result.put(key, ASSIGNMENTS.getProperty(key));
        }
        return result;
    }

    public static Identifier getTextureForPlayer(String rawPlayerName, SkinTextures original) {
        if (rawPlayerName == null || rawPlayerName.isBlank()) return null;
        String key = rawPlayerName.toLowerCase(Locale.ROOT);
        String fileName;
        synchronized (SkinStore.class) {
            initialize();
            fileName = ASSIGNMENTS.getProperty(key);
        }
        if (fileName == null) return null;

        Identifier cached = LOADED_TEXTURES.get(key);
        if (cached != null) return cached;

        Path skinPath = SKIN_DIR.resolve(fileName).normalize();
        if (!skinPath.startsWith(SKIN_DIR) || !Files.isRegularFile(skinPath)) return null;

        try (InputStream input = Files.newInputStream(skinPath)) {
            NativeImage image = NativeImage.read(input);
            if (image.getWidth() != 64 || image.getHeight() != 64) {
                image.close();
                LOGGER.warn("Ignoring invalid local skin for {}: expected 64x64 PNG", rawPlayerName);
                return null;
            }

            Identifier textureId = Identifier.of("localskinchanger", "player/" + key);
            NativeImageBackedTexture texture = new NativeImageBackedTexture(
                    () -> "Local skin for " + rawPlayerName,
                    image
            );
            MinecraftClient.getInstance().getTextureManager().registerTexture(textureId, texture);
            LOADED_TEXTURES.put(key, textureId);
            return textureId;
        } catch (IOException | RuntimeException exception) {
            LOGGER.error("Could not load local skin for " + rawPlayerName, exception);
            return null;
        }
    }

    private static String validatePlayerName(String rawName) throws IOException {
        String name = rawName == null ? "" : rawName.trim();
        if (!PLAYER_NAME.matcher(name).matches()) {
            throw new IOException("Spielernamen müssen 1–16 Zeichen haben (Buchstaben, Zahlen, _).");
        }
        return name;
    }

    private static void saveProperties() throws IOException {
        try (var output = Files.newOutputStream(CONFIG_FILE)) {
            ASSIGNMENTS.store(output, "Local Skin Changer - local player skin assignments");
        }
    }
}
