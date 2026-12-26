package com.shabanin.servermanager;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

/** Название, адрес, пароль и заметки одного сервера */
public class ServerEditScreen extends Screen {
    private final Screen parent;
    private final ServerEntry entry;
    private final boolean isNew;

    // черновик: не теряется при изменении размера окна
    private String name;
    private String address;
    private String password;
    private String notes;
    private boolean showPassword;

    private EditBox nameBox;
    private EditBox addressBox;
    private EditBox passwordBox;
    private MultiLineEditBox notesBox;

    public ServerEditScreen(Screen parent, ServerEntry entry, boolean isNew) {
        super(Component.literal(isNew ? "Новый сервер" : "Заметки о сервере"));
        this.parent = parent;
        this.entry = entry;
        this.isNew = isNew;
        this.name = entry.name;
        this.address = entry.address;
        this.password = entry.password;
        this.notes = entry.notes;
    }

    @Override
    protected void init() {
        int left = width / 2 - 154;

        nameBox = field(left, 32, 308, 64, name, v -> name = v);
        addressBox = field(left, 62, 308, 128, address, v -> address = v);
        passwordBox = field(left, 92, 184, 128, password, v -> password = v);
        passwordBox.addFormatter((text, start) -> FormattedCharSequence.forward(
                showPassword ? text : "*".repeat(text.length()), Style.EMPTY));

        addRenderableWidget(Button.builder(Component.literal(showPassword ? "Скрыть" : "Показать"), b -> {
            showPassword = !showPassword;
            b.setMessage(Component.literal(showPassword ? "Скрыть" : "Показать"));
        }).bounds(left + 188, 92, 56, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Копир."),
                        b -> minecraft.keyboardHandler.setClipboard(password))
                .bounds(left + 248, 92, 60, 20).build());

        notesBox = MultiLineEditBox.builder()
                .setX(left)
                .setY(122)
                .setPlaceholder(Component.literal("Пишите что угодно..."))
                .build(font, 308, Math.max(30, height - 158), Component.literal("Заметки"));
        notesBox.setCharacterLimit(10000);
        notesBox.setValue(notes);
        notesBox.setValueListener(v -> notes = v);
        addRenderableWidget(notesBox);

        addRenderableWidget(Button.builder(Component.literal("Сохранить"), b -> onClose())
                .bounds(left, height - 28, 152, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Отмена"), b -> minecraft.setScreen(parent))
                .bounds(left + 156, height - 28, 152, 20).build());
    }

    private EditBox field(int x, int y, int w, int max, String value, java.util.function.Consumer<String> save) {
        EditBox box = new EditBox(font, x, y, w, 20, Component.empty());
        box.setMaxLength(max);
        box.setValue(value);
        box.setResponder(save);
        return addRenderableWidget(box);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.drawCenteredString(font, title, width / 2, 8, 0xFFFFFFFF);
        int left = width / 2 - 154;
        g.drawString(font, "Название", left, 22, 0xFFAAAAAA);
        g.drawString(font, "Адрес (IP или домен)", left, 53, 0xFFAAAAAA);
        g.drawString(font, "Пароль (просто заметка)", left, 83, 0xFFAAAAAA);
        g.drawString(font, "Заметки", left, 113, 0xFFAAAAAA);
        super.render(g, mouseX, mouseY, partial);
    }

    /** Сохраняет и по кнопке, и по Esc */
    @Override
    public void onClose() {
        boolean empty = (name + address + password + notes).isBlank();
        if (!(isNew && empty)) {
            entry.name = name.trim();
            entry.address = address.trim();
            entry.password = password;
            entry.notes = notes;
            if (isNew) ServerStore.servers().add(entry);
            ServerStore.save();
        }
        minecraft.setScreen(parent);
    }
}
