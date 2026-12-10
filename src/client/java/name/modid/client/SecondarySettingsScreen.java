package name.modid.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SecondarySettingsScreen extends Screen {
	private static final List<List<ScriptField>> SCRIPT_FIELDS = List.of(
			List.of(
					new ScriptField("absorption", "absorption", "endabsorption"),
					new ScriptField("unluck", "unluck", "endunluck"),
					new ScriptField("bad_omen", "bad_omen", "endbad_omen"),
					new ScriptField("blindness", "blindness", "endblindness"),
					new ScriptField("breath_of_the_nautilus", "breath_of_the_nautilus", "endbreath_of_the_nautilus"),
					new ScriptField("conduit_power", "conduit_power", "endconduit_power"),
					new ScriptField("darkness", "darkness", "enddarkness"),
					new ScriptField("dolphins_grace", "dolphins_grace", "enddolphins_grace"),
					new ScriptField("fire_resistance", "fire_resistance", "endfire_resistance"),
					new ScriptField("freezing", "freezing", "endfreezing"),
					new ScriptField("glowing", "glowing", "endglowing"),
					new ScriptField("haste", "haste", "endhaste"),
					new ScriptField("health_boost", "health_boost", "endhealth_boost"),
					new ScriptField("hero_of_the_village", "hero_of_the_village", "endhero_of_the_village"),
					new ScriptField("hunger", "hunger", "endhunger"),
					new ScriptField("infested", "infested", "endinfested"),
					new ScriptField("instant_damage", "instant_damage", "endinstant_damage"),
					new ScriptField("instant_health", "instant_health", "endinstant_health"),
					new ScriptField("invisibility", "invisibility", "endinvisibility"),
					new ScriptField("jump_boost", "jump_boost", "endjump_boost"),
					new ScriptField("fire", "fire", "endfire"),
					new ScriptField("water", "water", "endwater"),
					new ScriptField("overworld", "enterOverWorld", "exitOverWorld")
			),
			List.of(
					new ScriptField("levitation", "levitation", "endlevitation"),
					new ScriptField("luck", "luck", "endluck"),
					new ScriptField("mining_fatigue", "mining_fatigue", "endmining_fatigue"),
					new ScriptField("nausea", "nausea", "endnausea"),
					new ScriptField("night_vision", "night_vision", "endnight_vision"),
					new ScriptField("oozing", "oozing", "endoozing"),
					new ScriptField("poison", "poison", "endpoison"),
					new ScriptField("raid_omen", "raid_omen", "endraid_omen"),
					new ScriptField("regeneration", "regeneration", "endregeneration"),
					new ScriptField("resistance", "resistance", "endresistance"),
					new ScriptField("saturation", "saturation", "endsaturation"),
					new ScriptField("slow_falling", "slow_falling", "endslow_falling"),
					new ScriptField("speed", "speed", "endspeed"),
					new ScriptField("strength", "strength", "endstrength"),
					new ScriptField("trial_omen", "trial_omen", "endtrial_omen"),
					new ScriptField("water_breathing", "water_breathing", "endwater_breathing"),
					new ScriptField("weakness", "weakness", "endweakness"),
					new ScriptField("weaving", "weaving", "endweaving"),
					new ScriptField("wind_charge", "wind_charge", "endwind_charge"),
					new ScriptField("wither", "wither", "endwither"),
					new ScriptField("lava", "lava", "endlava"),
					new ScriptField("nether", "enterNether", "exitNether"),
					new ScriptField("end", "enterEnd", "exitEnd")
			)
	);

	private record ScriptField(String label, String startKey, String endKey) {}

	private final Screen parent;
	private final Map<String, EditBox> scriptFields = new LinkedHashMap<>();
	private final Map<EditBox, Integer> fieldBaseY = new LinkedHashMap<>();
	private int scrollOffset;

	public SecondarySettingsScreen(Screen parent) {
		super(Component.translatable("screen.homeassistant-controll.secondary.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		ModConfig config = ModConfig.get();

		int columnWidth = 280;
		int fieldWidth = 74;
		int startX = Math.max(10, (this.width - columnWidth * 2) / 2);
		int y = 86;
		int rowHeight = 40;

		int[] xPositions = {startX, startX + columnWidth};
		scriptFields.clear();
		fieldBaseY.clear();
		for (int column = 0; column < SCRIPT_FIELDS.size(); column++) {
			List<ScriptField> columnFields = SCRIPT_FIELDS.get(column);
			for (int row = 0; row < columnFields.size(); row++) {
				ScriptField scriptField = columnFields.get(row);
				int fieldY = y + rowHeight * row;
				scriptFields.put(scriptField.startKey(), createField(xPositions[column], fieldY, fieldWidth, config.getScript(scriptField.startKey())));
				scriptFields.put(scriptField.endKey(), createField(xPositions[column] + 78, fieldY, fieldWidth, config.getScript(scriptField.endKey())));
			}
		}
		this.addRenderableWidget(Button.builder(
				Component.translatable("screen.homeassistant-controll.secondary.save"),
				button -> {
					saveScriptIds();
					this.minecraft.gui.setScreen(this.parent);
				})
				.bounds(this.width / 2 - 110, this.height - 40, 100, 20).build());

		this.addRenderableWidget(Button.builder(
				Component.translatable("screen.homeassistant-controll.secondary.back"),
				button -> this.minecraft.gui.setScreen(this.parent))
				.bounds(this.width / 2 + 10, this.height - 40, 100, 20).build());

		updateScroll();
	}

	private void saveScriptIds() {
		ModConfig savedConfig = ModConfig.get();
		for (Map.Entry<String, EditBox> entry : scriptFields.entrySet()) {
			savedConfig.setScript(entry.getKey(), entry.getValue().getValue());
		}
		savedConfig.save();
	}

	private EditBox createField(int x, int y, int width, String value) {
		EditBox field = new EditBox(this.font, x, y, width, 20, Component.empty());
		field.setMaxLength(512);
		field.setValue(value);
		fieldBaseY.put(field, y);
		this.addRenderableWidget(field);
		return field;
	}

	private int visibleTop() {
		return 48;
	}

	private int visibleBottom() {
		return this.height - 50;
	}

	private int maxScrollOffset() {
		int contentBottom = 86 + 23 * 40 + 20;
		return Math.max(1, contentBottom - visibleBottom());
	}

	private void updateScroll() {
		scrollOffset = Math.max(0, Math.min(scrollOffset, maxScrollOffset()));
		int top = visibleTop();
		int bottom = visibleBottom();

		for (Map.Entry<EditBox, Integer> entry : fieldBaseY.entrySet()) {
			EditBox field = entry.getKey();
			int y = entry.getValue() - scrollOffset;
			field.setY(y);
			field.visible = y + 20 >= top && y <= bottom;
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		scrollOffset -= (int) (verticalAmount * 20);
		scrollOffset = Math.max(0, Math.min(scrollOffset, maxScrollOffset()));
		updateScroll();
		return true;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		Component title = Component.translatable("screen.homeassistant-controll.secondary.title");
		graphics.text(this.font, title, (this.width - this.font.width(title)) / 2, 20, 0xFFFFFFFF, true);

		int columnWidth = 280;
		int startX = Math.max(10, (this.width - columnWidth * 2) / 2);
		int labelY = 70;
		int[] xPositions = {startX, startX + columnWidth};
		Component startHint = Component.translatable("screen.homeassistant-controll.secondary.start");
		Component endHint = Component.translatable("screen.homeassistant-controll.secondary.end");

		for (int column = 0; column < xPositions.length; column++) {
			graphics.text(this.font, startHint, xPositions[column], 32, 0xFFFFFFFF, true);
			graphics.text(this.font, endHint, xPositions[column] + 78, 32, 0xFFFFFFFF, true);
		}

		int top = visibleTop();
		int bottom = visibleBottom();
		graphics.enableScissor(0, top, this.width, bottom);
		for (int column = 0; column < SCRIPT_FIELDS.size(); column++) {
			List<ScriptField> columnFields = SCRIPT_FIELDS.get(column);
			for (int row = 0; row < columnFields.size(); row++) {
				Component label = Component.translatable(effectTranslationKey(columnFields.get(row).label()));
				int rowY = labelY + row * 40 - scrollOffset;
				graphics.text(this.font, label, xPositions[column], rowY, 0xFFFFFFFF, true);
			}
		}
		graphics.disableScissor();

		int maxScroll = maxScrollOffset();
		int scrollbarX = this.width - 8;
		int trackTop = top;
		int trackHeight = bottom - top;
		graphics.fill(scrollbarX, trackTop, scrollbarX + 5, bottom, 0x88000000);

		int thumbHeight = Math.max(20, trackHeight * trackHeight / (trackHeight + maxScroll));
		int thumbY = trackTop + (trackHeight - thumbHeight) * scrollOffset / maxScroll;
		graphics.fill(scrollbarX, thumbY, scrollbarX + 5, thumbY + thumbHeight, 0xCCFFFFFF);
	}

	private String effectTranslationKey(String effectId) {
		if (effectId.equals("fire") || effectId.equals("freezing")
				|| effectId.equals("water") || effectId.equals("lava") || effectId.equals("end") || effectId.equals("overworld") || effectId.equals("nether")) {
			return "effect.homeassistant-controll." + effectId;
		}
		if (effectId.equals("wind_charge")) {
			return "effect.minecraft.wind_charged";
		}
		return "effect.minecraft." + effectId;
	}
}
