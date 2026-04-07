package org.notionsmp.twistmycraft.client.config;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ElementListWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.client.gl.RenderPipelines;
import org.notionsmp.twistmycraft.client.ClientChatBridge;
import org.notionsmp.twistmycraft.config.StreamerClientConfig;
import org.notionsmp.twistmycraft.stream.StreamerManager;

import java.util.ArrayList;
import java.util.List;

public class StreamerConfigScreen extends Screen {
    private static final Identifier TWITCH_ICON = Identifier.of("twistmycraft", "textures/hud/twitch.png");
    private static final Identifier YOUTUBE_ICON = Identifier.of("twistmycraft", "textures/hud/youtube.png");

    private static final int ENTRY_PADDING_X = 4;
    private static final int ENTRY_CONTENT_HEIGHT = 18;
    private static final int ENTRY_GAP_Y = 4;
    private static final int ENTRY_ITEM_HEIGHT = ENTRY_CONTENT_HEIGHT + ENTRY_GAP_Y;
    private static final int ICON_SIZE = 16;
    private static final int ICON_TEXTURE_SIZE = 16;
    private static final int ICON_GAP = 4;
    private static final int ID_AREA_WIDTH = 150;
    private static final int TOGGLE_BUTTON_WIDTH = 60;
    private static final int REMOVE_BUTTON_WIDTH = 20;
    private static final int COLUMN_GAP = 6;

    private final Screen parent;
    private TextFieldWidget youtubeApiKeyField;
    private SourcesListWidget list;
    private StreamerClientConfig config;
    private int contentLeft;
    private int contentWidth;
    private int listTop;
    private int listHeaderY;

    public StreamerConfigScreen(Screen parent) {
        super(Text.literal("TwistMyCraft Streamer"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        config = StreamerClientConfig.load();

        contentWidth = Math.min(420, width - 40);
        int left = (width - contentWidth) / 2;
        contentLeft = left;
        int right = left + contentWidth;

        youtubeApiKeyField = new TextFieldWidget(textRenderer, left, 24, contentWidth, 20, Text.literal("YouTube API Key"));
        youtubeApiKeyField.setMaxLength(256);
        youtubeApiKeyField.setText(config.youtubeApiKey == null ? "" : config.youtubeApiKey);
        youtubeApiKeyField.setRenderTextProvider((text, firstCharacterIndex) -> {
            String masked = "*".repeat(Math.max(0, text.length()));
            return Text.literal(masked).asOrderedText();
        });
        addSelectableChild(youtubeApiKeyField);

        listHeaderY = youtubeApiKeyField.getY() + youtubeApiKeyField.getHeight() + 6;
        listTop = listHeaderY + textRenderer.fontHeight + 4;
        int listBottom = height - 64;
        list = new SourcesListWidget(client, contentWidth, listBottom - listTop, listTop, left, contentWidth);
        for (StreamerClientConfig.Source source : config.sources) {
            list.addSource(source);
        }
        addSelectableChild(list);

        int buttonY = height - 56;
        int buttonGap = 10;
        int preferredButtonW = 130;
        int computedButtonW = (contentWidth - buttonGap * 2) / 3;
        int buttonW = Math.min(preferredButtonW, computedButtonW);
        int buttonsTotalW = buttonW * 3 + buttonGap * 2;
        int buttonsLeft = left + Math.max(0, (contentWidth - buttonsTotalW) / 2);
        int buttonH = 20;

        addDrawableChild(ButtonWidget.builder(Text.literal("Add Twitch"), b -> {
            StreamerClientConfig.Source source = new StreamerClientConfig.Source(StreamerClientConfig.Platform.TWITCH, "", true, false);
            list.addSource(source);
        }).dimensions(buttonsLeft, buttonY, buttonW, buttonH).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Add YouTube"), b -> {
            StreamerClientConfig.Source source = new StreamerClientConfig.Source(StreamerClientConfig.Platform.YOUTUBE, "", true, false);
            list.addSource(source);
        }).dimensions(buttonsLeft + buttonW + buttonGap, buttonY, buttonW, buttonH).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> {
            applyAndSave();
            MinecraftClient.getInstance().setScreen(parent);
        }).dimensions(buttonsLeft + (buttonW + buttonGap) * 2, buttonY, buttonW, buttonH).build());
    }

    private void applyAndSave() {
        config.youtubeApiKey = youtubeApiKeyField.getText();
        config.sources = list.toSources();
        config.save();
        ClientChatBridge.reloadFromConfig();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getServer() != null && !mc.getServer().isDedicated()) {
            StreamerManager.reload(mc.getServer());
        }
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 8, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal("YouTube API Key"), youtubeApiKeyField.getX(), 14, 0xFFAAAAAA);
        youtubeApiKeyField.render(context, mouseX, mouseY, delta);

        int showChatX = contentLeft + ENTRY_PADDING_X + ID_AREA_WIDTH + COLUMN_GAP;
        int commandsX = showChatX + TOGGLE_BUTTON_WIDTH + COLUMN_GAP;
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Show Chat"), showChatX + TOGGLE_BUTTON_WIDTH / 2, listHeaderY, 0xFFAAAAAA);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Commands"), commandsX + TOGGLE_BUTTON_WIDTH / 2, listHeaderY, 0xFFAAAAAA);

        list.render(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
    }

    private static final class SourcesListWidget extends ElementListWidget<SourcesListWidget.SourceEntry> {
        private final int contentLeft;
        private final int contentWidth;

        private SourcesListWidget(MinecraftClient client, int width, int height, int top, int contentLeft, int contentWidth) {
            super(client, width, height, top, ENTRY_ITEM_HEIGHT);
            this.contentLeft = contentLeft;
            this.contentWidth = contentWidth;
            this.setX(contentLeft);
        }

        void addSource(StreamerClientConfig.Source source) {
            addEntry(new SourceEntry(source));
        }

        List<StreamerClientConfig.Source> toSources() {
            List<StreamerClientConfig.Source> out = new ArrayList<>();
            for (SourceEntry entry : children()) {
                StreamerClientConfig.Source src = entry.toSource();
                if (src.id == null || src.id.isBlank()) {
                    continue;
                }
                out.add(src);
            }
            return out;
        }

        @Override
        public int getRowWidth() {
            return contentWidth;
        }

        @Override
        public int getRowLeft() {
            return getX();
        }

        private final class SourceEntry extends ElementListWidget.Entry<SourceEntry> {
            private final StreamerClientConfig.Source source;
            private final TextFieldWidget idField;
            private final ButtonWidget showChatButton;
            private final ButtonWidget commandsButton;
            private final ButtonWidget removeButton;
            private final List<Element> children;

            private SourceEntry(StreamerClientConfig.Source source) {
                this.source = source;
                int idW = ID_AREA_WIDTH;
                int btnW = TOGGLE_BUTTON_WIDTH;
                int gap = COLUMN_GAP;

                idField = new TextFieldWidget(client.textRenderer, 0, 0, idW - ICON_SIZE - ICON_GAP, ENTRY_CONTENT_HEIGHT, Text.empty());
                idField.setText(source.id == null ? "" : source.id);
                idField.setChangedListener(v -> this.source.id = v);

                showChatButton = ButtonWidget.builder(Text.empty(), b -> {
                    this.source.showChat = !this.source.showChat;
                    updateButtonTexts();
                }).dimensions(0, 0, btnW, ENTRY_CONTENT_HEIGHT).build();

                commandsButton = ButtonWidget.builder(Text.empty(), b -> {
                    this.source.allowCommands = !this.source.allowCommands;
                    updateButtonTexts();
                }).dimensions(0, 0, btnW, ENTRY_CONTENT_HEIGHT).build();

                removeButton = ButtonWidget.builder(Text.literal("X"), b -> SourcesListWidget.this.removeEntry(this)).dimensions(0, 0, REMOVE_BUTTON_WIDTH, ENTRY_CONTENT_HEIGHT).build();

                children = List.of(idField, showChatButton, commandsButton, removeButton);
                updateButtonTexts();
            }

            private void updateButtonTexts() {
                Text placeholder = source.platform == StreamerClientConfig.Platform.TWITCH
                        ? Text.literal("username").formatted(Formatting.DARK_GRAY)
                        : Text.literal("channelId").formatted(Formatting.DARK_GRAY);
                idField.setPlaceholder(placeholder);
                showChatButton.setMessage(yesNo(source.showChat));
                commandsButton.setMessage(yesNo(source.allowCommands));
            }

            private static Text yesNo(boolean value) {
                return value ? Text.literal("Yes").formatted(Formatting.GREEN) : Text.literal("No").formatted(Formatting.RED);
            }

            private StreamerClientConfig.Source toSource() {
                return new StreamerClientConfig.Source(source.platform, idField.getText(), source.showChat, source.allowCommands);
            }

            @Override
            public List<? extends Element> children() {
                return children;
            }

            @Override
            public List<? extends Selectable> selectableChildren() {
                return List.of(idField, showChatButton, commandsButton, removeButton);
            }

            @Override
            public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta) {
                int baseX = x + ENTRY_PADDING_X;
                idField.setX(baseX + ICON_SIZE + ICON_GAP);
                idField.setY(y);
                showChatButton.setX(baseX + ID_AREA_WIDTH + COLUMN_GAP);
                showChatButton.setY(y);
                commandsButton.setX(baseX + ID_AREA_WIDTH + COLUMN_GAP + TOGGLE_BUTTON_WIDTH + COLUMN_GAP);
                commandsButton.setY(y);
                removeButton.setX(baseX + ID_AREA_WIDTH + COLUMN_GAP + (TOGGLE_BUTTON_WIDTH + COLUMN_GAP) * 2);
                removeButton.setY(y);

                Identifier icon = source.platform == StreamerClientConfig.Platform.TWITCH ? TWITCH_ICON : YOUTUBE_ICON;
                int iconY = y + (ENTRY_CONTENT_HEIGHT - ICON_SIZE) / 2;
                context.drawTexture(RenderPipelines.GUI_TEXTURED, icon, baseX, iconY, 0.0f, 0.0f, ICON_SIZE, ICON_SIZE, ICON_TEXTURE_SIZE, ICON_TEXTURE_SIZE);

                idField.render(context, mouseX, mouseY, tickDelta);

                showChatButton.setMessage(yesNo(source.showChat));
                commandsButton.setMessage(yesNo(source.allowCommands));

                showChatButton.render(context, mouseX, mouseY, tickDelta);
                commandsButton.render(context, mouseX, mouseY, tickDelta);
                removeButton.render(context, mouseX, mouseY, tickDelta);
            }
        }
    }
}
