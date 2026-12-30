package de.chatgpt.localskinchanger;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.IOException;
import java.nio.file.Path;

public final class SkinEditorScreen extends Screen {
    private TextFieldWidget playerNameField;
    private Path selectedPng;
    private String status = "Wähle einen Spielernamen und eine 64x64-PNG.";

    public SkinEditorScreen() {
        super(Text.literal("Local Skin Changer"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int top = this.height / 2 - 78;

        playerNameField = new TextFieldWidget(this.textRenderer, centerX - 100, top, 200, 20,
                Text.literal("Spielername"));
        playerNameField.setMaxLength(16);
        playerNameField.setPlaceholder(Text.literal("Minecraft-Spielername"));
        this.addDrawableChild(playerNameField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("PNG-Skin auswählen…"), button -> choosePng())
                .dimensions(centerX - 100, top + 28, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Skin anwenden"), button -> applySkin())
                .dimensions(centerX - 100, top + 56, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Skin zurücksetzen"), button -> resetSkin())
                .dimensions(centerX - 100, top + 84, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Schließen"), button -> close())
                .dimensions(centerX - 100, top + 118, 200, 20).build());

        this.setInitialFocus(playerNameField);
    }

    private void choosePng() {
        SwingUtilities.invokeLater(() -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Minecraft-Skin auswählen");
            chooser.setFileFilter(new FileNameExtensionFilter("Minecraft-Skins (*.png)", "png"));
            int result = chooser.showOpenDialog(null);
            if (result == JFileChooser.APPROVE_OPTION) {
                Path chosen = chooser.getSelectedFile().toPath();
                MinecraftClient.getInstance().execute(() -> {
                    selectedPng = chosen;
                    status = "Ausgewählt: " + chosen.getFileName();
                });
            }
        });
    }

    private void applySkin() {
        String playerName = playerNameField.getText().trim();
        if (selectedPng == null) {
            status = "Bitte zuerst eine PNG-Datei auswählen.";
            return;
        }
        try {
            String savedName = SkinStore.assign(playerName, selectedPng);
            status = "Skin für " + savedName + " gespeichert. Er wird lokal angezeigt.";
            LocalSkinChangerClient.setStatusMessage("Skin für " + savedName + " gesetzt.");
        } catch (IOException exception) {
            status = exception.getMessage();
        }
    }

    private void resetSkin() {
        try {
            String name = playerNameField.getText().trim();
            boolean removed = SkinStore.remove(name);
            status = removed ? "Lokaler Skin für " + name + " entfernt." : "Für " + name + " ist kein eigener Skin gespeichert.";
        } catch (IOException exception) {
            status = exception.getMessage();
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 112, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Nur auf deinem Client sichtbar · Taste O öffnet dieses Menü"),
                this.width / 2, this.height / 2 + 72, 0xAAAAAA);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(status),
                this.width / 2, this.height / 2 + 90, 0xFFFFFF);
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(null);
    }
}
