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
	private static final int COLUMN_WIDTH = 320;
	private static final int FIELD_WIDTH = 100;
	private static final int ROW_HEIGHT = 44;
	private static final int CONTENT_TOP = 84;
	private static final int LABEL_HEIGHT = 10;
	private static final int FIELD_GAP = 2;
	private static final int FOOTER_BUTTON_WIDTH = 100;
	private static final int FOOTER_BUTTON_GAP = 10;
	private static final int CATEGORY_BUTTON_WIDTH = 140;
	private static final int CATEGORY_BUTTON_GAP = 10;
	private static final int TWO_COLUMN_MIN_WIDTH = COLUMN_WIDTH * 2 + 40;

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
	private record ScreenLayout(int columnCount, int columnWidth, int fieldWidth, int startX) {}

	private final Screen parent;
	private final Map<String, EditBox> scriptFields = new LinkedHashMap<>();
	private int scrollOffset;
	private int selectedCategory;

	public SecondarySettingsScreen(Screen parent) {
		super(Component.translatable("screen.homeassistant-controll.secondary.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		ModConfig config = ModConfig.get();
		ScreenLayout layout = screenLayout();
		int categoryButtonWidth = Math.max(1, Math.min(CATEGORY_BUTTON_WIDTH, (this.width - 40 - CATEGORY_BUTTON_GAP) / 2));
		int categoryStartX = (this.width - categoryButtonWidth * 2 - CATEGORY_BUTTON_GAP) / 2;
		int environmentButtonX = layout.columnCount() == 2
				? layout.startX() + layout.columnWidth()
				: categoryStartX + categoryButtonWidth + CATEGORY_BUTTON_GAP;
		int footerButtonWidth = Math.max(1, Math.min(FOOTER_BUTTON_WIDTH,
				(this.width - 40 - FOOTER_BUTTON_GAP * 2) / 3));
		int footerWidth = footerButtonWidth * 3 + FOOTER_BUTTON_GAP * 2;
		int footerStartX = (this.width - footerWidth) / 2;
		scriptFields.clear();

		this.addRenderableWidget(Button.builder(
				Component.translatable("screen.homeassistant-controll.secondary.category.effects"),
				button -> {
					selectedCategory = 0;
					scrollOffset = 0;
					updateScroll();
				})
				.bounds(layout.startX(), 40, categoryButtonWidth, 20).build());

		this.addRenderableWidget(Button.builder(
				Component.translatable("screen.homeassistant-controll.secondary.category.environment"),
				button -> {
					selectedCategory = 1;
					scrollOffset = 0;
					updateScroll();
				})
				.bounds(environmentButtonX, 40, categoryButtonWidth, 20).build());

		for (int column = 0; column < SCRIPT_FIELDS.size(); column++) {
			List<ScriptField> columnFields = SCRIPT_FIELDS.get(column);
			int columnX = layout.startX() + (layout.columnCount() == 2 ? column * layout.columnWidth() : 0);
			for (ScriptField scriptField : columnFields) {
				scriptFields.put(scriptField.startKey(), createField(columnX, layout.fieldWidth(),
						config.getScript(scriptField.startKey())));
				scriptFields.put(scriptField.endKey(), createField(columnX + layout.fieldWidth() + 10, layout.fieldWidth(),
						config.getScript(scriptField.endKey())));
			}
		}

		this.addRenderableWidget(Button.builder(
				Component.translatable("screen.homeassistant-controll.secondary.save"),
				button -> {
					saveScriptIds();
					this.minecraft.gui.setScreen(this.parent);
				})
				.bounds(footerStartX + footerButtonWidth + FOOTER_BUTTON_GAP, this.height - 40,
						footerButtonWidth, 20).build());

		this.addRenderableWidget(Button.builder(
				Component.translatable("screen.homeassistant-controll.secondary.back"),
				button -> this.minecraft.gui.setScreen(this.parent))
				.bounds(footerStartX + (footerButtonWidth + FOOTER_BUTTON_GAP) * 2, this.height - 40,
						footerButtonWidth, 20).build());

		this.addRenderableWidget(Button.builder(
				Component.translatable("screen.homeassistant-controll.secondary.clear_all"),
				button -> clearAllFields())
				.bounds(footerStartX, this.height - 40, footerButtonWidth, 20).build());

		updateScroll();
	}

	private void saveScriptIds() {
		ModConfig savedConfig = ModConfig.get();
		for (Map.Entry<String, EditBox> entry : scriptFields.entrySet()) {
			savedConfig.setScript(entry.getKey(), entry.getValue().getValue());
		}
		savedConfig.save();
	}

	private void clearAllFields() {
		for (EditBox field : scriptFields.values()) {
			field.setValue("");
		}
	}

	private ScreenLayout screenLayout() {
		if (this.width >= TWO_COLUMN_MIN_WIDTH) {
			return new ScreenLayout(2, COLUMN_WIDTH, FIELD_WIDTH,
					Math.max(10, (this.width - COLUMN_WIDTH * 2) / 2));
		}

		int margin = Math.min(10, Math.max(1, this.width / 20));
		int columnWidth = Math.max(1, this.width - margin * 2);
		int fieldWidth = Math.max(1, (columnWidth - 10) / 2);
		return new ScreenLayout(1, columnWidth, fieldWidth, margin);
	}

	private EditBox createField(int x, int width, String value) {
		EditBox field = new EditBox(this.font, x, CONTENT_TOP + LABEL_HEIGHT + FIELD_GAP, width, 20, Component.empty());
		field.setMaxLength(512);
		field.setValue(value);
		field.visible = false;
		this.addRenderableWidget(field);
		return field;
	}

	private int visibleTop() {
		return CONTENT_TOP;
	}

	private int visibleBottom() {
		return Math.max(CONTENT_TOP + 1, this.height - 50);
	}

	private int maxScrollOffset() {
		int rowCount = visibleColumns().stream()
				.mapToInt(List::size)
				.max()
				.orElse(0);
		int contentBottom = CONTENT_TOP + Math.max(0, rowCount - 1) * ROW_HEIGHT + LABEL_HEIGHT + FIELD_GAP + 20;
		return Math.max(0, contentBottom - visibleBottom());
	}

	private void updateScroll() {
		scrollOffset = Math.max(0, Math.min(scrollOffset, maxScrollOffset()));
		int top = visibleTop();
		int bottom = visibleBottom();
		ScreenLayout layout = screenLayout();
		List<List<ScriptField>> columns = visibleColumns();

		for (EditBox field : scriptFields.values()) {
			field.visible = false;
		}

		for (int column = 0; column < columns.size(); column++) {
			List<ScriptField> fields = columns.get(column);
			for (int row = 0; row < fields.size(); row++) {
				ScriptField scriptField = fields.get(row);
				int labelY = CONTENT_TOP + row * ROW_HEIGHT - scrollOffset;
				int fieldY = labelY + LABEL_HEIGHT + FIELD_GAP;
				boolean visible = fieldY >= top && fieldY + 20 <= bottom;
				EditBox startField = scriptFields.get(scriptField.startKey());
				EditBox endField = scriptFields.get(scriptField.endKey());
				int columnX = layout.startX() + column * layout.columnWidth();
				startField.setX(columnX);
				startField.setY(fieldY);
				startField.visible = visible;
				endField.setX(columnX + layout.fieldWidth() + 10);
				endField.setY(fieldY);
				endField.visible = visible;
			}
		}
	}

	private List<List<ScriptField>> visibleColumns() {
		ScreenLayout layout = screenLayout();
		if (layout.columnCount() == 1) {
			List<ScriptField> fields = SCRIPT_FIELDS.stream()
					.flatMap(List::stream)
					.filter(field -> isEnvironmentField(field) == (selectedCategory == 1))
					.toList();
			return List.of(fields);
		}
		return SCRIPT_FIELDS.stream().map(this::visibleFields).toList();
	}

	private List<ScriptField> visibleFields(List<ScriptField> fields) {
		return fields.stream()
				.filter(field -> isEnvironmentField(field) == (selectedCategory == 1))
				.toList();
	}

	private boolean isEnvironmentField(ScriptField field) {
		return switch (field.label()) {
			case "fire", "water", "lava", "overworld", "nether", "end" -> true;
			default -> false;
		};
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		if (mouseY < visibleTop() || mouseY > visibleBottom() || maxScrollOffset() == 0) {
			return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
		}
		scrollOffset -= (int) (verticalAmount * 20);
		scrollOffset = Math.max(0, Math.min(scrollOffset, maxScrollOffset()));
		updateScroll();
		return true;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		Component title = Component.translatable("screen.homeassistant-controll.secondary.title");
		graphics.text(this.font, title, (this.width - this.font.width(title)) / 2, 14, 0xFFFFFFFF, true);

		ScreenLayout layout = screenLayout();
		List<List<ScriptField>> columns = visibleColumns();
		Component startHint = Component.translatable("screen.homeassistant-controll.secondary.start");
		Component endHint = Component.translatable("screen.homeassistant-controll.secondary.end");

		for (int column = 0; column < columns.size(); column++) {
			int columnX = layout.startX() + column * layout.columnWidth();
			graphics.text(this.font, startHint, columnX, 68, 0xFFAAAAAA, true);
			graphics.text(this.font, endHint, columnX + layout.fieldWidth() + 10, 68, 0xFFAAAAAA, true);
		}

		int top = visibleTop();
		int bottom = visibleBottom();
		graphics.enableScissor(0, top, this.width, bottom);

		for (int column = 0; column < columns.size(); column++) {
			List<ScriptField> columnFields = columns.get(column);
			for (int row = 0; row < columnFields.size(); row++) {
				ScriptField scriptField = columnFields.get(row);
				Component label = Component.translatable(effectTranslationKey(scriptField.label()));
				int rowY = CONTENT_TOP + row * ROW_HEIGHT - scrollOffset;
				graphics.text(this.font, label, layout.startX() + column * layout.columnWidth(),
						rowY, 0xFFFFFFFF, true);
			}
		}
		graphics.disableScissor();

		int maxScroll = maxScrollOffset();
		if (maxScroll == 0) {
			return;
		}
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
