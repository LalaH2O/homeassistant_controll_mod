package name.modid.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;

public class ConfigScreen extends Screen {
	private EditBox serverUrlField;
	private EditBox accessTokenField;
	private EditBox scriptIdField;
	private EditBox lightsIdField;
	private boolean hurtEnabled;
	private boolean lightLevelEnabled;
	private boolean masterSwitch;
	private boolean serverUrlValid = true;
	private boolean accessTokenValid = true;

	public ConfigScreen(Component title) {
		super(title);
	}

	@Override
	protected void init() {
		ModConfig config = ModConfig.get();

		int centerX = this.width / 2;
		int fieldWidth = 300;
		int fieldX = centerX - fieldWidth / 2;
		int startY = 35;
		int spacing = 40;

		serverUrlField = createField(fieldX, startY, config.getServerUrl(), "screen.homeassistant-controll.config.server_url");
		accessTokenField = createField(fieldX, startY + spacing, config.getAccessToken(), "screen.homeassistant-controll.config.access_token");
		scriptIdField = createField(fieldX, startY + spacing * 2, config.getScriptId(), "screen.homeassistant-controll.config.script_id");
		lightsIdField = createField(fieldX, startY + spacing * 3, config.getLightsId(), "screen.homeassistant-controll.config.light_id");
		
		hurtEnabled = config.isHurtEnabled();
		lightLevelEnabled = config.isLightLevelEnabled();
		masterSwitch = config.isMasterSwitchEnabled();

		this.addRenderableWidget(serverUrlField);
		this.addRenderableWidget(accessTokenField);
		this.addRenderableWidget(scriptIdField);
		this.addRenderableWidget(lightsIdField);

		int toggleX = fieldX + fieldWidth + 10;
		int toggleWidth = 120;

		this.addRenderableWidget(Button.builder(toggleLabel("screen.homeassistant-controll.config.master_switch", masterSwitch), button -> {
			masterSwitch = !masterSwitch;
			button.setMessage(toggleLabel("screen.homeassistant-controll.config.master_switch", masterSwitch));
		}).bounds(toggleX, startY, toggleWidth, 20).build());

		this.addRenderableWidget(Button.builder(toggleLabel("screen.homeassistant-controll.config.damage_trigger", hurtEnabled), button -> {
			hurtEnabled = !hurtEnabled;
			button.setMessage(toggleLabel("screen.homeassistant-controll.config.damage_trigger", hurtEnabled));
		}).bounds(toggleX, startY + spacing, toggleWidth, 20).build());

		this.addRenderableWidget(Button.builder(toggleLabel("screen.homeassistant-controll.config.light_level_sync", lightLevelEnabled), button -> {
			lightLevelEnabled = !lightLevelEnabled;
			button.setMessage(toggleLabel("screen.homeassistant-controll.config.light_level_sync", lightLevelEnabled));
		}).bounds(toggleX, startY + spacing * 2, toggleWidth, 20).build());

		int buttonY = startY + spacing * 4 + 10;
		int buttonWidth = 100;
		int buttonSpacing = 10;
		int totalButtonsWidth = buttonWidth * 3 + buttonSpacing * 2;
		int buttonStartX = centerX - totalButtonsWidth / 2;

		this.addRenderableWidget(Button.builder(Component.translatable("screen.homeassistant-controll.config.save"), button -> {
			validateAndSave(config);
		}).bounds(buttonStartX, buttonY, buttonWidth, 20).build());

		this.addRenderableWidget(Button.builder(Component.translatable("screen.homeassistant-controll.config.cancel"), button -> this.minecraft.gui.setScreen(null))
				.bounds(buttonStartX + buttonWidth + buttonSpacing, buttonY, buttonWidth, 20).build());

		this.addRenderableWidget(Button.builder(
				Component.translatable("screen.homeassistant-controll.config.more_settings"),
				button -> this.minecraft.gui.setScreen(new SecondarySettingsScreen(this)))
				.bounds(buttonStartX + (buttonWidth + buttonSpacing) * 2, buttonY, buttonWidth, 20).build());

		validateFields();
	}

	private void validateAndSave(ModConfig config) {
		validateFields();
		if (serverUrlValid && accessTokenValid) {
			config.setValues(serverUrlField.getValue(), accessTokenField.getValue(), scriptIdField.getValue(),
					lightsIdField.getValue(), hurtEnabled, lightLevelEnabled, masterSwitch);
			config.save();
			this.minecraft.gui.setScreen(null);
		}
	}

	private void validateFields() {
		String serverUrl = serverUrlField.getValue().trim();
		String accessToken = accessTokenField.getValue().trim();
		
		serverUrlValid = serverUrl.isEmpty() || (serverUrl.startsWith("http://") || serverUrl.startsWith("https://"));
		accessTokenValid = accessToken.isEmpty() || accessToken.length() >= 10;
		
		serverUrlField.setTextColor(serverUrlValid ? 0xFFFFFFFF : 0xFFFF5555);
		accessTokenField.setTextColor(accessTokenValid ? 0xFFFFFFFF : 0xFFFF5555);
	}

	private Component toggleLabel(String key, boolean enabled) {
		return Component.translatable(key, Component.translatable(
				enabled ? "screen.homeassistant-controll.config.on" : "screen.homeassistant-controll.config.off"));
	}

	private EditBox createField(int x, int y, String value, String hintKey) {
		EditBox field = new EditBox(this.font, x, y, 300, 20, Component.translatable(hintKey));
		field.setMaxLength(512);
		field.setValue(value);
		field.setResponder(text -> validateFields());
		return field;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		int centerX = this.width / 2;
		int fieldWidth = 300;
		int fieldX = centerX - fieldWidth / 2;
		int startY = 35;
		int spacing = 40;

		renderSectionHeader(graphics, "screen.homeassistant-controll.config.connection_section", fieldX, startY - 25);
		renderFieldLabel(graphics, "screen.homeassistant-controll.config.server_url", fieldX, startY - 15);
		renderFieldLabel(graphics, "screen.homeassistant-controll.config.access_token", fieldX, startY + spacing - 15);
		
		renderSectionHeader(graphics, "screen.homeassistant-controll.config.triggers_section", fieldX, startY + spacing * 2 - 25);
		renderFieldLabel(graphics, "screen.homeassistant-controll.config.script_id", fieldX, startY + spacing * 2 - 15);
		renderFieldLabel(graphics, "screen.homeassistant-controll.config.light_id", fieldX, startY + spacing * 3 - 15);

		renderToggleLabels(graphics, fieldX + fieldWidth + 10, startY, spacing);

		if (!serverUrlValid && !serverUrlField.getValue().trim().isEmpty()) {
			renderValidationError(graphics, "screen.homeassistant-controll.config.invalid_url", fieldX, startY + 22);
		}
		if (!accessTokenValid && !accessTokenField.getValue().trim().isEmpty()) {
			renderValidationError(graphics, "screen.homeassistant-controll.config.invalid_token", fieldX, startY + spacing + 22);
		}

		renderHelpText(graphics, centerX, startY + spacing * 4 + 40);
	}

	private void renderSectionHeader(GuiGraphicsExtractor graphics, String key, int x, int y) {
		Component header = Component.translatable(key);
		graphics.text(this.font, header, x, y, 0xFFAAAAAA, true);
	}

	private void renderFieldLabel(GuiGraphicsExtractor graphics, String key, int x, int y) {
		Component label = Component.translatable(key);
		graphics.text(this.font, label, x, y, 0xFFFFFFFF, true);
	}

	private void renderToggleLabels(GuiGraphicsExtractor graphics, int x, int startY, int spacing) {
		graphics.text(this.font, Component.translatable("screen.homeassistant-controll.config.master_switch"), x, startY - 15, 0xFFFFFFFF, true);
		graphics.text(this.font, Component.translatable("screen.homeassistant-controll.config.damage_trigger"), x, startY + spacing - 15, 0xFFFFFFFF, true);
		graphics.text(this.font, Component.translatable("screen.homeassistant-controll.config.light_level_sync"), x, startY + spacing * 2 - 15, 0xFFFFFFFF, true);
	}

	private void renderValidationError(GuiGraphicsExtractor graphics, String key, int x, int y) {
		Component error = Component.translatable(key);
		graphics.text(this.font, error, x, y, 0xFFFF5555, true);
	}

	private void renderHelpText(GuiGraphicsExtractor graphics, int centerX, int y) {
		Component help = Component.translatable("screen.homeassistant-controll.config.help_text");
		graphics.text(this.font, help, centerX - this.font.width(help) / 2, y, 0xFF888888, true);
	}
}
