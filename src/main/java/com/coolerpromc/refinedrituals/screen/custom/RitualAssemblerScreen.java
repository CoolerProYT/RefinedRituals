package com.coolerpromc.refinedrituals.screen.custom;

import com.coolerpromc.refinedrituals.RefinedRituals;
import com.coolerpromc.refinedrituals.core.AssemblerStatus;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.common.api.RefinedStorageClientApi;
import com.refinedmods.refinedstorage.common.api.support.resource.ResourceRendering;
import com.refinedmods.refinedstorage.common.support.ResourceSlotRendering;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class RitualAssemblerScreen extends AbstractContainerScreen<RitualAssemblerMenu> {
    public static final ResourceLocation TEXTURE = RefinedRituals.id("textures/gui/ritual_assembler.png");
    private static final int TEXT_COLOR = 0xFF404040;
    private static final int GRAY_TEXT_COLOR = 0xFF707070;
    private static final int SLOT_SIZE = 18;
    private static final int SLOT_Y = 81;
    private static final int INPUT_X = 9;
    private static final int INPUT_COLUMN_COUNT = 6;
    private static final int INPUT_SLOT_COUNT = 12;
    private static final int OUTPUT_X = 151;
    private static final int OUTPUT_COLUMN_COUNT = 1;
    private static final int OUTPUT_SLOT_COUNT = 2;
    private static final int ARROW_X = 121;
    private static final int ARROW_Y = 90;
    private static final int ARROW_U = 176;
    private static final int ARROW_V = 0;
    private static final int ARROW_WIDTH = 24;
    private static final int ARROW_HEIGHT = 17;

    private Button showCoreButton;
    private Button clearLinkButton;
    private Button cancelButton;
    private int arrowTicks = 0;

    public RitualAssemblerScreen(RitualAssemblerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 144;
    }

    @Override
    protected void init() {
        super.init();
        this.showCoreButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.refinedrituals.show_core"), button -> showCore())
                .bounds(this.leftPos + 8, this.topPos + 42, 79, 16)
                .tooltip(Tooltip.create(Component.translatable("gui.refinedrituals.show_core.tooltip")))
                .build());
        this.clearLinkButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.refinedrituals.clear_link"), button -> clickMenuButton(RitualAssemblerMenu.CLEAR_LINK_BUTTON_ID))
                .bounds(this.leftPos + 89, this.topPos + 42, 79, 16)
                .tooltip(Tooltip.create(Component.translatable("gui.refinedrituals.clear_link.tooltip")))
                .build());
        this.cancelButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.refinedrituals.cancel"), button -> clickMenuButton(RitualAssemblerMenu.CANCEL_BUTTON_ID))
                .bounds(this.leftPos + 8, this.topPos + 121, 160, 16)
                .tooltip(Tooltip.create(Component.translatable("gui.refinedrituals.cancel.tooltip")))
                .build());
        updateButtons();
    }

    @Override
    protected void containerTick() {
        this.arrowTicks++;
        updateButtons();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        if (this.menu.getStatus().state() == AssemblerStatus.State.WORKING) {
            int progress = Math.min(this.arrowTicks % (ARROW_WIDTH + 6), ARROW_WIDTH);
            graphics.blit(TEXTURE, this.leftPos + ARROW_X, this.topPos + ARROW_Y, ARROW_U, ARROW_V, progress, ARROW_HEIGHT, 256, 256);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        AssemblerStatus status = this.menu.getStatus();
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, TEXT_COLOR, false);

        renderCore(graphics, status);
        renderState(graphics, status);
        renderResources(graphics, status.inputs(), INPUT_X, INPUT_COLUMN_COUNT, INPUT_SLOT_COUNT);
        renderResources(graphics, status.outputs(), OUTPUT_X, OUTPUT_COLUMN_COUNT, OUTPUT_SLOT_COUNT);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        AssemblerStatus status = this.menu.getStatus();
        ResourceAmount hoveredResource = getHoveredResource(status.inputs(), INPUT_X, INPUT_COLUMN_COUNT, INPUT_SLOT_COUNT, mouseX, mouseY);
        if (hoveredResource == null) {
            hoveredResource = getHoveredResource(status.outputs(), OUTPUT_X, OUTPUT_COLUMN_COUNT, OUTPUT_SLOT_COUNT, mouseX, mouseY);
        }

        if (hoveredResource != null) {
            renderResourceTooltip(graphics, hoveredResource, mouseX, mouseY);
        } else if (isHovering(8, 64, 160, 11, mouseX, mouseY)) {
            switch (status.state()) {
                case WORKING -> graphics.renderTooltip(this.font, Component.translatable("gui.refinedrituals.timeout", AssemblerStatus.formatTicks(status.timeout())), mouseX, mouseY);
                case NEEDS_ITEM -> renderWrappedTooltip(graphics, Component.translatable("gui.refinedrituals.needs_item", status.getStateText()), mouseX, mouseY);
                case NEEDS_PICKAXE -> renderWrappedTooltip(graphics, Component.translatable("gui.refinedrituals.needs_pickaxe"), mouseX, mouseY);
                case NEEDS_ESSENCE -> renderWrappedTooltip(graphics, Component.translatable("gui.refinedrituals.needs_essence", status.getStateText()), mouseX, mouseY);
                case NO_POWER -> renderWrappedTooltip(graphics, Component.translatable("gui.refinedrituals.no_power"), mouseX, mouseY);
                case PATTERN_REFUSED -> renderWrappedTooltip(graphics, Component.translatable("gui.refinedrituals.pattern_refused"), mouseX, mouseY);
                default -> {
                }
            }
        } else if (status.corePos().isEmpty() && isHovering(8, 18, 160, 20, mouseX, mouseY)) {
            renderWrappedTooltip(graphics, Component.translatable("gui.refinedrituals.no_core.tooltip"), mouseX, mouseY);
        }
    }

    private void renderCore(GuiGraphics graphics, AssemblerStatus status) {
        if (status.corePos().isPresent()) {
            BlockPos corePos = status.corePos().get();
            String coordinates = corePos.getX() + ", " + corePos.getY() + ", " + corePos.getZ();
            String key = status.linked() ? "gui.refinedrituals.core_line.linked" : "gui.refinedrituals.core_line.detected";

            graphics.renderItem(status.coreStack(), 9, 20);
            graphics.drawString(this.font, trimText(status.coreName(), 136), 31, 20, TEXT_COLOR, false);
            graphics.drawString(this.font, trimText(Component.translatable(key, coordinates), 136), 31, 30, GRAY_TEXT_COLOR, false);
        } else {
            graphics.drawString(this.font, Component.translatable("gui.refinedrituals.no_core"), 31, 20, TEXT_COLOR, false);
            graphics.drawString(this.font, trimText(Component.translatable("gui.refinedrituals.no_core.hint"), 136), 31, 30, GRAY_TEXT_COLOR, false);
        }
    }

    private void renderState(GuiGraphics graphics, AssemblerStatus status) {
        graphics.fill(9, 67, 14, 72, 0xFF373737);
        graphics.fill(10, 68, 13, 71, getStateColor(status.state()));
        graphics.drawString(this.font, trimText(status.getStateText(), 150), 18, 66, TEXT_COLOR, false);

        if (status.state() == AssemblerStatus.State.WORKING) {
            String time = AssemblerStatus.formatTicks(status.elapsedTicks());
            graphics.drawString(this.font, time, 167 - this.font.width(time), 66, GRAY_TEXT_COLOR, false);
        }
    }

    private void renderResources(GuiGraphics graphics, List<ResourceAmount> resources, int startX, int columnCount, int slotCount) {
        for (int i = 0; i < Math.min(resources.size(), slotCount); i++) {
            ResourceAmount resource = resources.get(i);
            ResourceRendering rendering = getRendering(resource);
            int x = startX + (i % columnCount) * SLOT_SIZE;
            int y = SLOT_Y + (i / columnCount) * SLOT_SIZE;
            rendering.render(resource.resource(), graphics, x, y);
            if (resource.amount() > 1) {
                ResourceSlotRendering.renderAmount(graphics, x, y, resource.amount(), rendering);
            }
        }
    }

    private void renderResourceTooltip(GuiGraphics graphics, ResourceAmount resource, int mouseX, int mouseY) {
        if (resource.resource() instanceof ItemResource item) {
            graphics.renderTooltip(this.font, item.toItemStack(), mouseX, mouseY);
            return;
        }

        ResourceRendering rendering = getRendering(resource);
        List<Component> lines = new ArrayList<>(rendering.getTooltip(resource.resource()));
        lines.add(Component.literal(rendering.formatAmount(resource.amount())).withStyle(ChatFormatting.GRAY));
        graphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
    }

    private static ResourceRendering getRendering(ResourceAmount resource) {
        return RefinedStorageClientApi.INSTANCE.getResourceRendering(resource.resource().getClass());
    }

    private void renderWrappedTooltip(GuiGraphics graphics, Component text, int mouseX, int mouseY) {
        graphics.renderTooltip(this.font, this.font.split(text, 170), mouseX, mouseY);
    }

    private @Nullable ResourceAmount getHoveredResource(List<ResourceAmount> resources, int startX, int columnCount, int slotCount, int mouseX, int mouseY) {
        for (int i = 0; i < Math.min(resources.size(), slotCount); i++) {
            if (isHovering(startX + (i % columnCount) * SLOT_SIZE, SLOT_Y + (i / columnCount) * SLOT_SIZE, 16, 16, mouseX, mouseY)) {
                return resources.get(i);
            }
        }
        return null;
    }

    private String trimText(Component text, int maxWidth) {
        String string = text.getString();
        if (this.font.width(string) <= maxWidth) {
            return string;
        }
        return this.font.plainSubstrByWidth(string, maxWidth - this.font.width("...")) + "...";
    }

    private int getStateColor(AssemblerStatus.State state) {
        return switch (state) {
            case NO_CORE, INVALID_CORE, DISABLED_CORE, PATTERN_REFUSED -> 0xFFE04848;
            case IDLE -> 0xFF9A9A9A;
            case WORKING -> 0xFF2F9FE0;
            case NEEDS_ITEM, NEEDS_PICKAXE, NO_POWER, NEEDS_ESSENCE, RECOVERING, RETURNING -> 0xFFF0B040;
        };
    }

    private void updateButtons() {
        AssemblerStatus status = this.menu.getStatus();
        this.showCoreButton.active = status.corePos().isPresent();
        this.clearLinkButton.active = status.linked();
        this.cancelButton.active = status.isCrafting();
    }

    private void clickMenuButton(int buttonId) {
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
    }

    private void showCore() {
        if (this.menu.getStatus().corePos().isEmpty() || this.minecraft.level == null) {
            return;
        }

        Vec3 start = Vec3.atCenterOf(this.menu.getPos()).add(0, 0.7, 0);
        Vec3 end = Vec3.atCenterOf(this.menu.getStatus().corePos().get()).add(0, 0.7, 0);
        this.onClose();

        int count = Math.max(1, (int) (start.distanceTo(end) * 4));
        for (int i = 0; i <= count; i++) {
            Vec3 point = start.lerp(end, (double) i / count);
            this.minecraft.level.addParticle(ParticleTypes.END_ROD, point.x, point.y, point.z, 0, 0, 0);
        }
        for (int i = 0; i < 24; i++) {
            double angle = Math.PI * 2 * i / 24;
            this.minecraft.level.addParticle(ParticleTypes.END_ROD, end.x + Math.cos(angle) * 0.8, end.y - 0.4, end.z + Math.sin(angle) * 0.8, 0, 0.02, 0);
        }
    }
}
