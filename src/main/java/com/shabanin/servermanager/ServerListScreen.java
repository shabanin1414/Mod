package com.shabanin.servermanager;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Список серверов: зайти, открыть заметки, удалить */
public class ServerListScreen extends Screen {
    private final Screen parent;
    private int page;

    public ServerListScreen(Screen parent) {
        super(Component.literal("Server Manager"));
        this.parent = parent;
    }

    private int perPage() {
        return Math.max(1, (height - 90) / 24);
    }

    private int pages() {
        return Math.max(1, (ServerStore.servers().size() + perPage() - 1) / perPage());
    }

    @Override
    protected void init() {
        List<ServerEntry> servers = ServerStore.servers();
        page = Math.max(0, Math.min(page, pages() - 1));

        int left = width / 2 - 154;
        int y = 32;
        int end = Math.min(servers.size(), (page + 1) * perPage());
        for (int i = page * perPage(); i < end; i++) {
            ServerEntry e = servers.get(i);
            Button join = Button.builder(Component.literal("▶ " + e.title()), b -> Joiner.join(this, e))
                    .bounds(left, y, 200, 20).build();
            join.active = Joiner.canJoin(e);
            addRenderableWidget(join);
            addRenderableWidget(Button.builder(Component.literal("Заметки"),
                            b -> minecraft.setScreen(new ServerEditScreen(this, e, false)))
                    .bounds(left + 204, y, 80, 20).build());
            addRenderableWidget(Button.builder(Component.literal("✕"), b -> confirmDelete(e))
                    .bounds(left + 288, y, 20, 20).build());
            y += 24;
        }

        int bottom = height - 28;
        Button prev = Button.builder(Component.literal("<"), b -> turn(-1))
                .bounds(left, bottom, 20, 20).build();
        prev.active = page > 0;
        addRenderableWidget(prev);
        addRenderableWidget(Button.builder(Component.literal("+ Добавить сервер"),
                        b -> minecraft.setScreen(new ServerEditScreen(this, new ServerEntry(), true)))
                .bounds(left + 24, bottom, 128, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose())
                .bounds(left + 156, bottom, 128, 20).build());
        Button next = Button.builder(Component.literal(">"), b -> turn(1))
                .bounds(left + 288, bottom, 20, 20).build();
        next.active = page < pages() - 1;
        addRenderableWidget(next);
    }

    private void turn(int step) {
        int target = Math.max(0, Math.min(page + step, pages() - 1));
        if (target != page) {
            page = target;
            rebuildWidgets();
        }
    }

    private void confirmDelete(ServerEntry e) {
        minecraft.setScreen(new ConfirmScreen(yes -> {
            if (yes) {
                ServerStore.servers().remove(e);
                ServerStore.save();
            }
            minecraft.setScreen(this);
        }, Component.literal("Удалить сервер «" + e.title() + "»?"),
                Component.literal("Заметки и пароль тоже удалятся")));
    }

    @Override
    public boolean mouseScrolled(double x, double y, double deltaX, double deltaY) {
        turn(deltaY > 0 ? -1 : 1);
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.drawCenteredString(font, title, width / 2, 12, 0xFFFFFFFF);
        if (ServerStore.servers().isEmpty()) {
            g.drawCenteredString(font, "Пока пусто. Нажмите «Добавить сервер»", width / 2, height / 2 - 10, 0xFFAAAAAA);
        }
        super.render(g, mouseX, mouseY, partial);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
