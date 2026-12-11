package name.modid.client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

import com.mojang.blaze3d.platform.InputConstants;

import name.modid.HomeassistantControll;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class HomeassistantControllClient implements ClientModInitializer {
	private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();
	private static float lastHealth = -1.0F;
	private static int lastLight = -3;
	private static String lastLightTarget = "";
	private static int flashPrevention = -3;
	private static final Map<String, Boolean> previousTriggerStates = new HashMap<>();
	private static boolean stateInitialized = false;

	private static final List<StateTrigger> EFFECT_TRIGGERS = List.of(
			new StateTrigger("absorption", player -> player.hasEffect(MobEffects.ABSORPTION), config -> config.getScript("absorption"), config -> config.getScript("endabsorption")),
			new StateTrigger("unluck", player -> player.hasEffect(MobEffects.UNLUCK), config -> config.getScript("unluck"), config -> config.getScript("endunluck")),
			new StateTrigger("bad_omen", player -> player.hasEffect(MobEffects.BAD_OMEN), config -> config.getScript("bad_omen"), config -> config.getScript("endbad_omen")),
			new StateTrigger("blindness", player -> player.hasEffect(MobEffects.BLINDNESS), config -> config.getScript("blindness"), config -> config.getScript("endblindness")),
			new StateTrigger("breath_of_the_nautilus", player -> player.hasEffect(MobEffects.BREATH_OF_THE_NAUTILUS), config -> config.getScript("breath_of_the_nautilus"), config -> config.getScript("endbreath_of_the_nautilus")),
			new StateTrigger("conduit_power", player -> player.hasEffect(MobEffects.CONDUIT_POWER), config -> config.getScript("conduit_power"), config -> config.getScript("endconduit_power")),
			new StateTrigger("darkness", player -> player.hasEffect(MobEffects.DARKNESS), config -> config.getScript("darkness"), config -> config.getScript("enddarkness")),
			new StateTrigger("dolphins_grace", player -> player.hasEffect(MobEffects.DOLPHINS_GRACE), config -> config.getScript("dolphins_grace"), config -> config.getScript("enddolphins_grace")),
			new StateTrigger("fire_resistance", player -> player.hasEffect(MobEffects.FIRE_RESISTANCE), config -> config.getScript("fire_resistance"), config -> config.getScript("endfire_resistance")),
			new StateTrigger("freezing", player -> player.getTicksFrozen() > 0, config -> config.getScript("freezing"), config -> config.getScript("endfreezing")),
			new StateTrigger("glowing", player -> player.hasEffect(MobEffects.GLOWING), config -> config.getScript("glowing"), config -> config.getScript("endglowing")),
			new StateTrigger("haste", player -> player.hasEffect(MobEffects.HASTE), config -> config.getScript("haste"), config -> config.getScript("endhaste")),
			new StateTrigger("health_boost", player -> player.hasEffect(MobEffects.HEALTH_BOOST), config -> config.getScript("health_boost"), config -> config.getScript("endhealth_boost")),
			new StateTrigger("hero_of_the_village", player -> player.hasEffect(MobEffects.HERO_OF_THE_VILLAGE), config -> config.getScript("hero_of_the_village"), config -> config.getScript("endhero_of_the_village")),
			new StateTrigger("hunger", player -> player.hasEffect(MobEffects.HUNGER), config -> config.getScript("hunger"), config -> config.getScript("endhunger")),
			new StateTrigger("infested", player -> player.hasEffect(MobEffects.INFESTED), config -> config.getScript("infested"), config -> config.getScript("endinfested")),
			new StateTrigger("instant_damage", player -> player.hasEffect(MobEffects.INSTANT_DAMAGE), config -> config.getScript("instant_damage"), config -> config.getScript("endinstant_damage")),
			new StateTrigger("instant_health", player -> player.hasEffect(MobEffects.INSTANT_HEALTH), config -> config.getScript("instant_health"), config -> config.getScript("endinstant_health")),
			new StateTrigger("invisibility", player -> player.hasEffect(MobEffects.INVISIBILITY), config -> config.getScript("invisibility"), config -> config.getScript("endinvisibility")),
			new StateTrigger("jump_boost", player -> player.hasEffect(MobEffects.JUMP_BOOST), config -> config.getScript("jump_boost"), config -> config.getScript("endjump_boost")),
			new StateTrigger("levitation", player -> player.hasEffect(MobEffects.LEVITATION), config -> config.getScript("levitation"), config -> config.getScript("endlevitation")),
			new StateTrigger("luck", player -> player.hasEffect(MobEffects.LUCK), config -> config.getScript("luck"), config -> config.getScript("endluck")),
			new StateTrigger("mining_fatigue", player -> player.hasEffect(MobEffects.MINING_FATIGUE), config -> config.getScript("mining_fatigue"), config -> config.getScript("endmining_fatigue")),
			new StateTrigger("nausea", player -> player.hasEffect(MobEffects.NAUSEA), config -> config.getScript("nausea"), config -> config.getScript("endnausea")),
			new StateTrigger("night_vision", player -> player.hasEffect(MobEffects.NIGHT_VISION), config -> config.getScript("night_vision"), config -> config.getScript("endnight_vision")),
			new StateTrigger("oozing", player -> player.hasEffect(MobEffects.OOZING), config -> config.getScript("oozing"), config -> config.getScript("endoozing")),
			new StateTrigger("poison", player -> player.hasEffect(MobEffects.POISON), config -> config.getScript("poison"), config -> config.getScript("endpoison")),
			new StateTrigger("raid_omen", player -> player.hasEffect(MobEffects.RAID_OMEN), config -> config.getScript("raid_omen"), config -> config.getScript("endraid_omen")),
			new StateTrigger("regeneration", player -> player.hasEffect(MobEffects.REGENERATION), config -> config.getScript("regeneration"), config -> config.getScript("endregeneration")),
			new StateTrigger("resistance", player -> player.hasEffect(MobEffects.RESISTANCE), config -> config.getScript("resistance"), config -> config.getScript("endresistance")),
			new StateTrigger("saturation", player -> player.hasEffect(MobEffects.SATURATION), config -> config.getScript("saturation"), config -> config.getScript("endsaturation")),
			new StateTrigger("slow_falling", player -> player.hasEffect(MobEffects.SLOW_FALLING), config -> config.getScript("slow_falling"), config -> config.getScript("endslow_falling")),
			new StateTrigger("speed", player -> player.hasEffect(MobEffects.SPEED), config -> config.getScript("speed"), config -> config.getScript("endspeed")),
			new StateTrigger("strength", player -> player.hasEffect(MobEffects.STRENGTH), config -> config.getScript("strength"), config -> config.getScript("endstrength")),
			new StateTrigger("trial_omen", player -> player.hasEffect(MobEffects.TRIAL_OMEN), config -> config.getScript("trial_omen"), config -> config.getScript("endtrial_omen")),
			new StateTrigger("water_breathing", player -> player.hasEffect(MobEffects.WATER_BREATHING), config -> config.getScript("water_breathing"), config -> config.getScript("endwater_breathing")),
			new StateTrigger("weakness", player -> player.hasEffect(MobEffects.WEAKNESS), config -> config.getScript("weakness"), config -> config.getScript("endweakness")),
			new StateTrigger("weaving", player -> player.hasEffect(MobEffects.WEAVING), config -> config.getScript("weaving"), config -> config.getScript("endweaving")),
			new StateTrigger("wind_charge", player -> player.hasEffect(MobEffects.WIND_CHARGED), config -> config.getScript("wind_charge"), config -> config.getScript("endwind_charge")),
			new StateTrigger("wither", player -> player.hasEffect(MobEffects.WITHER), config -> config.getScript("wither"), config -> config.getScript("endwither"))
	);

	private static final List<StateTrigger> ENVIRONMENT_TRIGGERS = List.of(
			new StateTrigger("fire", Player::isOnFire, config -> config.getScript("fire"), config -> config.getScript("endfire")),
			new StateTrigger("water", Player::isInWater, config -> config.getScript("water"), config -> config.getScript("endwater")),
			new StateTrigger("lava", Player::isInLava, config -> config.getScript("lava"), config -> config.getScript("endlava"))
	);

	private static final List<StateTrigger> DIMENSION_TRIGGERS = List.of(
			new StateTrigger("overworld", player -> player.level().dimension() == Level.OVERWORLD, config -> config.getScript("enterOverWorld"), config -> config.getScript("exitOverWorld")),
			new StateTrigger("nether", player -> player.level().dimension() == Level.NETHER, config -> config.getScript("enterNether"), config -> config.getScript("exitNether")),
			new StateTrigger("end", player -> player.level().dimension() == Level.END, config -> config.getScript("enterEnd"), config -> config.getScript("exitEnd"))
	);

	private static final List<List<StateTrigger>> TRIGGER_GROUPS = List.of(
			EFFECT_TRIGGERS,
			ENVIRONMENT_TRIGGERS,
			DIMENSION_TRIGGERS
	);

	private record StateTrigger(
			String id,
			Predicate<Player> isActive,
			Function<ModConfig, String> startScript,
			Function<ModConfig, String> endScript
	) {}

	private static final KeyMapping OPEN_CONFIG_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.homeassistant-controll.open_config",
			InputConstants.Type.KEYBOARD,
			InputConstants.KEY_K,
			KeyMapping.Category.MISC
	));

	static Component getOpenConfigKeyMessage() {
		return OPEN_CONFIG_KEY.getTranslatedKeyMessage();
	}

	@Override
	public void onInitializeClient() {
		ModConfig config = ModConfig.get();
		HomeassistantControll.LOGGER.info(
				"Light-level sync initialized: master={}, enabled={}, target={}",
				config.isMasterSwitchEnabled(),
				config.isLightLevelEnabled(),
				config.getLightsId()
		);
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			Player player = client.player;
			if (client.player == null) {
				lastHealth = -1.0F;
				stateInitialized = false;
			} else {
				float currentHealth = client.player.getHealth();
				if (ModConfig.get().isMasterSwitchEnabled() && ModConfig.get().isHurtEnabled()
						&& lastHealth >= 0.0F && currentHealth < lastHealth) {
					HomeassistantControll.LOGGER.info("{} took damage", client.player.getName().getString());
					triggerHomeAssistantScript(ModConfig.get().getScriptId());
				}
				lastHealth = currentHealth;

				if (!stateInitialized) {
					stateInitialized = true;
					for (List<StateTrigger> triggers : TRIGGER_GROUPS) {
						for (StateTrigger trigger : triggers) {
							previousTriggerStates.put(trigger.id(), trigger.isActive().test(player));
						}
					}
				}
			}

			while (OPEN_CONFIG_KEY.consumeClick()) {
				client.gui.setScreen(new ConfigScreen(
						Component.translatable("screen.homeassistant-controll.config.title")));
			}

			if (ModConfig.get().isMasterSwitchEnabled() && ModConfig.get().isLightLevelEnabled()
					&& client.player != null && client.level != null) {
				String lightsId = ModConfig.get().getLightsId();

				if (!lightsId.equals(lastLightTarget)) {
					lastLightTarget = lightsId;
					lastLight = -3;
				}

				BlockPos lightPosition = BlockPos.containing(client.player.getEyePosition());
				int totalLight = client.level.getMaxLocalRawBrightness(lightPosition);

				if (totalLight != lastLight) {
					flashPrevention = totalLight;
					if (flashPrevention == totalLight){
						lastLight = totalLight;
						float brightness = totalLight * 100.0F / 15.0F;
						setLightBrightness(lightsId, brightness);
					}
				}
			} else {
				lastLight = -3;
			}

			if (config.isMasterSwitchEnabled() && player != null) {
				processTriggerStarts(EFFECT_TRIGGERS, player, config);
				processTriggerEnds(EFFECT_TRIGGERS, player, config);

				for (StateTrigger trigger : ENVIRONMENT_TRIGGERS) {
					processTrigger(trigger, player, config);
				}

				processTriggerStarts(DIMENSION_TRIGGERS, player, config);
				processTriggerEnds(DIMENSION_TRIGGERS, player, config);
			}

		});
	}

	private static void processTriggerStarts(List<StateTrigger> triggers, Player player, ModConfig config) {
		for (StateTrigger trigger : triggers) {
			if (trigger.isActive().test(player) && !previousTriggerStates.getOrDefault(trigger.id(), false)) {
				previousTriggerStates.put(trigger.id(), true);
				triggerHomeAssistantScript(trigger.startScript().apply(config));
			}
		}
	}

	private static void processTriggerEnds(List<StateTrigger> triggers, Player player, ModConfig config) {
		for (StateTrigger trigger : triggers) {
			if (!trigger.isActive().test(player) && previousTriggerStates.getOrDefault(trigger.id(), false)) {
				previousTriggerStates.put(trigger.id(), false);
				triggerHomeAssistantScript(trigger.endScript().apply(config));
			}
		}
	}

	private static void processTrigger(StateTrigger trigger, Player player, ModConfig config) {
		boolean isActive = trigger.isActive().test(player);
		boolean wasActive = previousTriggerStates.getOrDefault(trigger.id(), false);
		if (isActive != wasActive) {
			previousTriggerStates.put(trigger.id(), isActive);
			Function<ModConfig, String> script = isActive ? trigger.startScript() : trigger.endScript();
			triggerHomeAssistantScript(script.apply(config));
		}
	}

	private static void triggerHomeAssistantScript(String scriptId) {
		HomeassistantControll.LOGGER.info("Triggering script: {}", scriptId);
		if (scriptId.isBlank()) {
			return;
		}

		if (scriptId.contains(";")) {
			for (String item : scriptId.split("\\s*;\\s*")) {
				if (!item.isBlank()) {
					triggerHomeAssistantScript(item.trim());
				}
			}
			return;
		}

		ModConfig config = ModConfig.get();
		if (config.getServerUrl().isBlank() || config.getAccessToken().isBlank() || scriptId.isBlank()) {
			HomeassistantControll.LOGGER.warn("Home Assistant configuration is incomplete; cannot trigger script");
			return;
		}

		String url = config.getServerUrl().replaceAll("/+$", "") + "/api/services/script/"
				+ removeEntityDomain(scriptId, "script");
		String body = "{}";

		try {
			HttpRequest request = HttpRequest.newBuilder()
					.uri(URI.create(url))
					.header("Authorization", "Bearer " + config.getAccessToken())
					.header("Content-Type", "application/json")
					.POST(HttpRequest.BodyPublishers.ofString(body))
					.build();

			HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
					.thenAccept(response -> {
						if (response.statusCode() / 100 != 2) {
							HomeassistantControll.LOGGER.error(
									"Home Assistant returned HTTP {}: {}",
									response.statusCode(),
									response.body()
							);
						}
					})
					.exceptionally(error -> {
						HomeassistantControll.LOGGER.error("Could not trigger Home Assistant script", error);
						return null;
					});
		} catch (IllegalArgumentException exception) {
			HomeassistantControll.LOGGER.error("Invalid Home Assistant server URL: {}", url, exception);
		}
	}

	private static void setLightBrightness(String lightId, float brightness) {
		HomeassistantControll.LOGGER.info("setting bright: {}; {}", lightId, brightness);
		ModConfig config = ModConfig.get();
		if (config.getServerUrl().isBlank() || config.getAccessToken().isBlank() || lightId.isBlank()) {
			HomeassistantControll.LOGGER.warn("Home Assistant configuration is incomplete; cannot change light");
			return;
		}

		String target = buildLightTarget(lightId);
		int brightnessPercent = Math.round(Math.max(0.0F, Math.min(100.0F, brightness)));

		if (brightnessPercent <= 1) {
			String url = config.getServerUrl().replaceAll("/+$", "") + "/api/services/light/turn_off";
			String body = """
					{%s}
					""".formatted(target);

			try {
				HttpRequest request = HttpRequest.newBuilder()
						.uri(URI.create(url))
						.header("Authorization", "Bearer " + config.getAccessToken())
						.header("Content-Type", "application/json")
						.POST(HttpRequest.BodyPublishers.ofString(body))
						.build();

				HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
						.thenAccept(response -> {
							if (response.statusCode() / 100 != 2) {
								HomeassistantControll.LOGGER.error(
										"Home Assistant returned HTTP {}: {}",
										response.statusCode(),
										response.body()
								);
							}
						})
						.exceptionally((Throwable error) -> {
							HomeassistantControll.LOGGER.error("Could not set Home Assistant light brightness", error);
							return null;
						});
			} catch (IllegalArgumentException exception) {
				HomeassistantControll.LOGGER.error("Invalid Home Assistant server URL: {}", url, exception);
			}

			return;
		}

		String url = config.getServerUrl().replaceAll("/+$", "") + "/api/services/light/turn_on";
		String body = """
				{%s,"brightness_pct":%d}
				""".formatted(target, brightnessPercent);

		try {
			HttpRequest request = HttpRequest.newBuilder()
					.uri(URI.create(url))
					.header("Authorization", "Bearer " + config.getAccessToken())
					.header("Content-Type", "application/json")
					.POST(HttpRequest.BodyPublishers.ofString(body))
					.build();

			HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
					.thenAccept(response -> {
						if (response.statusCode() / 100 != 2) {
							HomeassistantControll.LOGGER.error(
									"Home Assistant returned HTTP {}: {}",
									response.statusCode(),
									response.body()
							);
						}
					})
					.exceptionally((Throwable error) -> {
						HomeassistantControll.LOGGER.error("Could not set Home Assistant light brightness", error);
						return null;
					});
		} catch (IllegalArgumentException exception) {
			HomeassistantControll.LOGGER.error("Invalid Home Assistant server URL: {}", url, exception);
		}
	}

	private static String normalizeEntityId(String entityId, String domain) {
		return entityId.contains(".") ? entityId : domain + "." + entityId;
	}

	private static String buildLightTarget(String configuredId) {
		String id = configuredId.trim();
		if (id.startsWith("area:")) {
			return "\"area_id\":\"" + id.substring("area:".length()) + "\"";
		}
		if (id.startsWith("room:")) {
			return "\"area_id\":\"" + id.substring("room:".length()) + "\"";
		}
		return "\"entity_id\":\"" + normalizeEntityId(id, "light") + "\"";
	}

	private static String removeEntityDomain(String entityId, String domain) {
		String prefix = domain + ".";
		return entityId.startsWith(prefix) ? entityId.substring(prefix.length()) : entityId;
	}

}
