package name.modid.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import name.modid.HomeassistantControll;

public final class ModConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("homeassistant-controll.json");

	private String serverUrl = "";
	private String accessToken = "";
	@SerializedName(value = "scriptId", alternate = "entityId")
	private String scriptId = "";
	private String lightsId = "";
	private boolean hurt = true;
	private boolean lightlevel = true;
	private boolean masterSwitch = true;
	private Map<String, String> scripts = defaultScriptValues();

	private static final List<String> SCRIPT_KEYS = List.of("endabsorption", "absorption", "endunluck", "unluck", "endbad_omen", "bad_omen", "endblindness", "blindness", "endbreath_of_the_nautilus", "breath_of_the_nautilus", "endconduit_power", "conduit_power", "enddarkness", "darkness", "enddolphins_grace", "dolphins_grace", "endfire_resistance", "fire_resistance", "endfreezing", "freezing", "endglowing", "glowing", "endhaste", "haste", "endhealth_boost", "health_boost", "endhero_of_the_village", "hero_of_the_village", "endhunger", "hunger", "endinfested", "infested", "endinstant_damage", "instant_damage", "endinstant_health", "instant_health", "endinvisibility", "invisibility", "endjump_boost", "jump_boost", "endlevitation", "levitation", "endluck", "luck", "endmining_fatigue", "mining_fatigue", "endnausea", "nausea", "endnight_vision", "night_vision", "endoozing", "oozing", "endpoison", "poison", "endraid_omen", "raid_omen", "endregeneration", "regeneration", "endresistance", "resistance", "endsaturation", "saturation", "endslow_falling", "slow_falling", "endspeed", "speed", "endstrength", "strength", "endtrial_omen", "trial_omen", "endwater_breathing", "water_breathing", "endweakness", "weakness", "endweaving", "weaving", "endwind_charge", "wind_charge", "endwither", "wither", "fire", "endfire", "water", "endwater", "lava", "endlava", "enterOverWorld", "exitOverWorld", "enterNether", "exitNether", "enterEnd", "exitEnd");
	private static final ModConfig INSTANCE = load();

	public static ModConfig get() {
		return INSTANCE;
	}

	public String getServerUrl() { return serverUrl; }

	public String getAccessToken() { return accessToken; }

	public String getScriptId() { return scriptId; }

	public String getLightsId() { return lightsId; }

	public boolean isHurtEnabled() {
		return hurt;
	}

	public boolean isLightLevelEnabled() {
		return lightlevel;
	}

	public boolean isMasterSwitchEnabled() {
		return masterSwitch;
	}

	public void setValues(String serverUrl, String accessToken, String scriptId, String lightsId,
			boolean hurt, boolean lightlevel, boolean masterSwitch) {
		this.serverUrl = serverUrl;
		this.accessToken = accessToken;
		this.scriptId = scriptId;
		this.lightsId = lightsId;
		this.hurt = hurt;
		this.lightlevel = lightlevel;
		this.masterSwitch = masterSwitch;
	}

	public String getScript(String key) {
		validateScriptKey(key);
		return scripts.get(key);
	}

	public void setScript(String key, String value) {
		validateScriptKey(key);
		scripts.put(key, value);
	}

	private void validateScriptKey(String key) {
		if (!SCRIPT_KEYS.contains(key)) {
			throw new IllegalArgumentException("Unknown script key: " + key);
		}
	}

	private static Map<String, String> defaultScriptValues() {
		Map<String, String> values = new LinkedHashMap<>();
		for (String key : SCRIPT_KEYS) {
			values.put(key, "");
		}
		return values;
	}

	public void save() {
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer writer = Files.newBufferedWriter(FILE)) {
				GSON.toJson(this, writer);
			}
		} catch (IOException exception) {
			HomeassistantControll.LOGGER.error("Could not save configuration to {}", FILE, exception);
		}
	}

	private static ModConfig load() {
		if (!Files.exists(FILE)) {
			return new ModConfig();
		}

		try (Reader reader = Files.newBufferedReader(FILE)) {
			JsonElement root = JsonParser.parseReader(reader);
			if (!root.isJsonObject()) {
				throw new JsonParseException("Configuration root must be a JSON object");
			}

			JsonObject configJson = root.getAsJsonObject();
			JsonElement scriptsElement = configJson.remove("scripts");
			JsonObject scriptsJson = new JsonObject();
			if (scriptsElement != null) {
				if (!scriptsElement.isJsonObject()) {
					throw new JsonParseException("Configuration scripts must be a JSON object");
				}
				scriptsJson = scriptsElement.getAsJsonObject();
			}

			boolean migratedLegacyScripts = false;
			for (String propertyName : new ArrayList<>(configJson.keySet())) {
				if (propertyName.endsWith("Script")) {
					String scriptKey = propertyName.substring(0, propertyName.length() - "Script".length());
					if (!scriptsJson.has(scriptKey)) {
						scriptsJson.add(scriptKey, configJson.get(propertyName).deepCopy());
					}
					configJson.remove(propertyName);
					migratedLegacyScripts = true;
				}
			}
			configJson.add("scripts", scriptsJson);

			ModConfig config = GSON.fromJson(configJson, ModConfig.class);
			if (config != null) {
				config.normalizeScriptValues();
				if (migratedLegacyScripts) {
					config.save();
				}
				return config;
			}
			return new ModConfig();
		} catch (IOException | JsonParseException exception) {
			HomeassistantControll.LOGGER.error("Could not load configuration from {}", FILE, exception);
			return new ModConfig();
		}
	}

	private void normalizeScriptValues() {
		Map<String, String> normalized = defaultScriptValues();
		if (scripts != null) {
			normalized.putAll(scripts);
		}
		for (String key : SCRIPT_KEYS) {
			if (normalized.get(key) == null) {
				normalized.put(key, "");
			}
		}
		scripts = normalized;
	}
}
