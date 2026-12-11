package name.modid.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
	private static final int CONTENT_MARGIN = 24;
	private static final int COLUMN_GAP = 32;
	private static final int CONNECTION_HEADER_Y = 32;
	private static final int SERVER_LABEL_Y = 51;
	private static final int SERVER_FIELD_Y = 64;
	private static final int ACCESS_TOKEN_LABEL_Y = 99;
	private static final int ACCESS_TOKEN_FIELD_Y = 112;
	private static final int TRIGGERS_HEADER_Y = 154;
	private static final int SCRIPT_LABEL_Y = 173;
	private static final int SCRIPT_FIELD_Y = 186;
	private static final int LIGHT_LABEL_Y = 224;
	private static final int LIGHT_FIELD_Y = 237;
	private static final int TOGGLE_WIDTH = 200;
	private static final int TOGGLE_HEIGHT = 20;
	private static final int SCROLLBAR_WIDTH = 4;

	private record Layout(int contentX, int leftWidth, int rightX, int rightWidth,
			int buttonStartX, int buttonWidth, int buttonGap, boolean compactFooter,
			int moreButtonX, int moreButtonWidth) {}

	private EditBox serverUrlField;
	private EditBox accessTokenField;
	private EditBox scriptIdField;
	private EditBox lightsIdField;
	private Button masterSwitchButton;
	private Button damageTriggerButton;
	private Button lightLevelButton;
	private boolean hurtEnabled;
	private boolean lightLevelEnabled;
	private boolean masterSwitch;
	private boolean serverUrlValid = true;
	private boolean accessTokenValid = true;
	private int scrollOffset;

	public ConfigScreen(Component title) {
		super(title);
	}

	@Override
	protected void init() {
		ModConfig config = ModConfig.get();
		Layout layout = layout();

		serverUrlField = createField(layout.contentX(), SERVER_FIELD_Y, layout.leftWidth(), config.getServerUrl(),
				"screen.homeassistant-controll.config.server_url");
		accessTokenField = createField(layout.contentX(), ACCESS_TOKEN_FIELD_Y, layout.leftWidth(), config.getAccessToken(),
				"screen.homeassistant-controll.config.access_token");
		scriptIdField = createField(layout.contentX(), SCRIPT_FIELD_Y, layout.leftWidth(), config.getScriptId(),
				"screen.homeassistant-controll.config.script_id");
		lightsIdField = createField(layout.contentX(), LIGHT_FIELD_Y, layout.leftWidth(), config.getLightsId(),
				"screen.homeassistant-controll.config.light_id");

		hurtEnabled = config.isHurtEnabled();
		lightLevelEnabled = config.isLightLevelEnabled();
		masterSwitch = config.isMasterSwitchEnabled();

		this.addRenderableWidget(serverUrlField);
		this.addRenderableWidget(accessTokenField);
		this.addRenderableWidget(scriptIdField);
		this.addRenderableWidget(lightsIdField);

		int toggleWidth = Math.min(TOGGLE_WIDTH, layout.rightWidth());
		masterSwitchButton = Button.builder(toggleLabel("screen.homeassistant-controll.config.master_switch", masterSwitch), button -> {
			masterSwitch = !masterSwitch;
			button.setMessage(toggleLabel("screen.homeassistant-controll.config.master_switch", masterSwitch));
		}).bounds(layout.rightX(), SERVER_FIELD_Y, toggleWidth, TOGGLE_HEIGHT).build();
		this.addRenderableWidget(masterSwitchButton);

		damageTriggerButton = Button.builder(toggleLabel("screen.homeassistant-controll.config.damage_trigger", hurtEnabled), button -> {
			hurtEnabled = !hurtEnabled;
			button.setMessage(toggleLabel("screen.homeassistant-controll.config.damage_trigger", hurtEnabled));
		}).bounds(layout.rightX(), SCRIPT_FIELD_Y, toggleWidth, TOGGLE_HEIGHT).build();
		this.addRenderableWidget(damageTriggerButton);

		lightLevelButton = Button.builder(toggleLabel("screen.homeassistant-controll.config.light_level_sync", lightLevelEnabled), button -> {
			lightLevelEnabled = !lightLevelEnabled;
			button.setMessage(toggleLabel("screen.homeassistant-controll.config.light_level_sync", lightLevelEnabled));
		}).bounds(layout.rightX(), LIGHT_FIELD_Y, toggleWidth, TOGGLE_HEIGHT).build();
		this.addRenderableWidget(lightLevelButton);

		int buttonY = this.height - 46;

		this.addRenderableWidget(Button.builder(Component.translatable("screen.homeassistant-controll.config.save"), button -> {
			validateAndSave(config);
		}).bounds(layout.buttonStartX(), buttonY, layout.buttonWidth(), 20).build());

		this.addRenderableWidget(Button.builder(Component.translatable("screen.homeassistant-controll.config.cancel"), button -> this.minecraft.gui.setScreen(null))
				.bounds(layout.buttonStartX() + layout.buttonWidth() + layout.buttonGap(), buttonY, layout.buttonWidth(), 20).build());

		this.addRenderableWidget(Button.builder(
				Component.translatable("screen.homeassistant-controll.config.more_settings"),
				button -> this.minecraft.gui.setScreen(new SecondarySettingsScreen(this)))
				.bounds(layout.moreButtonX(), layout.compactFooter() ? this.height - 72 : buttonY,
						layout.moreButtonWidth(), 20).build());

		scrollOffset = 0;
		updateScroll();
		validateFields();
	}

	private Layout layout() {
		int contentWidth = Math.max(1, Math.min(700, this.width - CONTENT_MARGIN * 2));
		int contentX = (this.width - contentWidth) / 2;
		int columnGap = Math.min(COLUMN_GAP, Math.max(8, contentWidth / 12));
		int leftWidth = Math.max(1, (contentWidth - columnGap) * 56 / 100);
		int rightX = contentX + leftWidth + columnGap;
		int rightWidth = Math.max(1, contentWidth - leftWidth - columnGap);
		boolean compactFooter = this.width < 440;
		int buttonGap = compactFooter ? 8 : 12;
		int buttonWidth = compactFooter
				? Math.max(1, Math.min(100, (this.width - 40 - buttonGap) / 2))
				: Math.max(1, Math.min(150, (contentWidth - buttonGap * 2) / 3));
		int buttonStartX = compactFooter
				? (this.width - (buttonWidth * 2 + buttonGap)) / 2
				: (this.width - (buttonWidth * 3 + buttonGap * 2)) / 2;
		int moreButtonWidth = compactFooter
				? Math.max(1, Math.min(150, this.width - 40))
				: buttonWidth;
		int moreButtonX = compactFooter
				? (this.width - moreButtonWidth) / 2
				: buttonStartX + (buttonWidth + buttonGap) * 2;
		return new Layout(contentX, leftWidth, rightX, rightWidth, buttonStartX, buttonWidth, buttonGap,
				compactFooter, moreButtonX, moreButtonWidth);
	}

	private int viewportTop() {
		return CONNECTION_HEADER_Y;
	}

	private int viewportBottom() {
		int footerTop = this.height - (layout().compactFooter() ? 72 : 46);
		return Math.max(viewportTop() + 1, footerTop - 12);
	}

	private int maxScrollOffset() {
		return Math.max(0, LIGHT_FIELD_Y + 20 - viewportBottom());
	}

	private void updateScroll() {
		scrollOffset = Math.max(0, Math.min(scrollOffset, maxScrollOffset()));
		int top = viewportTop();
		int bottom = viewportBottom();

		setWidgetPosition(serverUrlField, SERVER_FIELD_Y, top, bottom);
		setWidgetPosition(accessTokenField, ACCESS_TOKEN_FIELD_Y, top, bottom);
		setWidgetPosition(scriptIdField, SCRIPT_FIELD_Y, top, bottom);
		setWidgetPosition(lightsIdField, LIGHT_FIELD_Y, top, bottom);
		setWidgetPosition(masterSwitchButton, SERVER_FIELD_Y, top, bottom);
		setWidgetPosition(damageTriggerButton, SCRIPT_FIELD_Y, top, bottom);
		setWidgetPosition(lightLevelButton, LIGHT_FIELD_Y, top, bottom);
	}

	private void setWidgetPosition(EditBox widget, int baseY, int top, int bottom) {
		int y = baseY - scrollOffset;
		widget.setY(y);
		widget.visible = y >= top && y + 20 <= bottom;
	}

	private void setWidgetPosition(Button widget, int baseY, int top, int bottom) {
		int y = baseY - scrollOffset;
		widget.setY(y);
		widget.visible = y >= top && y + TOGGLE_HEIGHT <= bottom;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		if (mouseY < viewportTop() || mouseY > viewportBottom() || maxScrollOffset() == 0) {
			return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
		}
		scrollOffset = Math.max(0, Math.min(maxScrollOffset(), scrollOffset - (int) (verticalAmount * 20)));
		updateScroll();
		return true;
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

	private EditBox createField(int x, int y, int width, String value, String hintKey) {
		EditBox field = new EditBox(this.font, x, y, width, 20, Component.translatable(hintKey));
		field.setMaxLength(512);
		field.setValue(value);
		field.setResponder(text -> validateFields());
		return field;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		Layout layout = layout();
		Component title = Component.translatable("screen.homeassistant-controll.config.title");
		graphics.text(this.font, title, (this.width - this.font.width(title)) / 2, 12, 0xFFFFFFFF, true);

		int top = viewportTop();
		int bottom = viewportBottom();
		graphics.enableScissor(0, top, this.width, bottom);
		renderSectionHeader(graphics, "screen.homeassistant-controll.config.connection_section",
				layout.contentX(), CONNECTION_HEADER_Y - scrollOffset);
		renderFieldLabel(graphics, "screen.homeassistant-controll.config.server_url",
				layout.contentX(), SERVER_LABEL_Y - scrollOffset);
		renderFieldLabel(graphics, "screen.homeassistant-controll.config.access_token",
				layout.contentX(), ACCESS_TOKEN_LABEL_Y - scrollOffset);

		renderSectionHeader(graphics, "screen.homeassistant-controll.config.triggers_section",
				layout.contentX(), TRIGGERS_HEADER_Y - scrollOffset);
		renderFieldLabel(graphics, "screen.homeassistant-controll.config.script_id",
				layout.contentX(), SCRIPT_LABEL_Y - scrollOffset);
		renderFieldLabel(graphics, "screen.homeassistant-controll.config.light_id",
				layout.contentX(), LIGHT_LABEL_Y - scrollOffset);
		renderSectionHeader(graphics, "screen.homeassistant-controll.config.automation_section",
				layout.rightX(), CONNECTION_HEADER_Y - scrollOffset);

		if (!serverUrlValid && !serverUrlField.getValue().trim().isEmpty()) {
			renderValidationError(graphics, "screen.homeassistant-controll.config.invalid_url",
					layout.contentX(), SERVER_FIELD_Y + 21 - scrollOffset);
		}
		if (!accessTokenValid && !accessTokenField.getValue().trim().isEmpty()) {
			renderValidationError(graphics, "screen.homeassistant-controll.config.invalid_token",
					layout.contentX(), ACCESS_TOKEN_FIELD_Y + 21 - scrollOffset);
		}
		graphics.disableScissor();

		int maxScroll = maxScrollOffset();
		if (maxScroll > 0) {
			int trackHeight = bottom - top;
			int thumbHeight = Math.max(20, trackHeight * trackHeight / (trackHeight + maxScroll));
			int thumbY = top + (trackHeight - thumbHeight) * scrollOffset / maxScroll;
			graphics.fill(this.width - SCROLLBAR_WIDTH - 2, top,
					this.width - 2, bottom, 0x88000000);
			graphics.fill(this.width - SCROLLBAR_WIDTH - 2, thumbY,
					this.width - 2, thumbY + thumbHeight, 0xCCFFFFFF);
		}

		renderHelpText(graphics, this.width / 2, this.height - 17);
	}

	private void renderSectionHeader(GuiGraphicsExtractor graphics, String key, int x, int y) {
		Component header = Component.translatable(key);
		graphics.text(this.font, header, x, y, 0xFFAAAAAA, true);
	}

	private void renderFieldLabel(GuiGraphicsExtractor graphics, String key, int x, int y) {
		Component label = Component.translatable(key);
		graphics.text(this.font, label, x, y, 0xFFFFFFFF, true);
	}

	private void renderValidationError(GuiGraphicsExtractor graphics, String key, int x, int y) {
		Component error = Component.translatable(key);
		graphics.text(this.font, error, x, y, 0xFFFF5555, true);
	}

	private void renderHelpText(GuiGraphicsExtractor graphics, int centerX, int y) {
		Component help = Component.translatable("screen.homeassistant-controll.config.help_text",
				HomeassistantControllClient.getOpenConfigKeyMessage());
		graphics.text(this.font, help, centerX - this.font.width(help) / 2, y, 0xFF888888, true);
	}
}
