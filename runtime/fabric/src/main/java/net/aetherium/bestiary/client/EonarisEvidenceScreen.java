package net.aetherium.bestiary.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class EonarisEvidenceScreen extends Screen {
    private final String speciesId;
    private final String evidenceId;

    public EonarisEvidenceScreen(String speciesId, String evidenceId) {
        super(Text.literal("EÓNARIS — Nueva evidencia"));
        this.speciesId = speciesId;
        this.evidenceId = evidenceId;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        int center = this.width / 2;
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("EÓNARIS"), center, this.height / 2 - 42, 0xE8C979);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Una nueva memoria ha sido registrada"), center, this.height / 2 - 20, 0xF0E8D7);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(speciesId), center, this.height / 2 + 4, 0x9AD6B0);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Evidencia: " + evidenceId), center, this.height / 2 + 22, 0xC8C0B5);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Pulsa ESC para volver al mundo"), center, this.height / 2 + 48, 0xAAA39A);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
