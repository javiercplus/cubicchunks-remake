package io.github.opencubicchunks.cubicchunks.core.client;

import io.github.opencubicchunks.cubicchunks.api.util.MathUtil;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorldType;
import io.github.opencubicchunks.cubicchunks.api.worldgen.VanillaCompatibilityGeneratorProviderBase;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.CubicChunksConfig;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.client.IGuiCreateWorld;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.client.IGuiOptionsRowList;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.selectable.client.IGuiVideoSettings;
import io.github.opencubicchunks.cubicchunks.core.server.ICubicPlayerList;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraft.client.gui.GuiOptionsRowList;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldType;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/client/ClientEventHandler.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class ClientEventHandler {
    @SubscribeEvent
    public void onWorldClientTickEvent(TickEvent.ClientTickEvent evt) {
        ICubicWorldInternal world = FMLClientHandler.instance().getWorldClient();
        if (world != null && !Minecraft.func_71410_x().func_147113_T() && evt.phase == TickEvent.Phase.END && world.isCubicWorld()) {
            world.tickCubicWorld();
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        ICubicPlayerList playerList = FMLCommonHandler.instance().getMinecraftServerInstance().func_184103_al();
        int prevDist = playerList.getVerticalViewDistance();
        int newDist = CubicChunksConfig.verticalCubeLoadDistance;
        if (prevDist != newDist) {
            CubicChunks.LOGGER.info("Changing vertical view distance to {}, from {}", Integer.valueOf(newDist), Integer.valueOf(prevDist));
            playerList.setVerticalViewDistance(newDist);
        }
    }

    @SubscribeEvent
    public void initGuiEvent(GuiScreenEvent.InitGuiEvent.Post event) {
        IGuiVideoSettings gui = event.getGui();
        if (gui instanceof GuiVideoSettings) {
            IGuiVideoSettings iGuiVideoSettings = (GuiVideoSettings) gui;
            if (!FMLClientHandler.instance().hasOptifine()) {
                IGuiOptionsRowList gowl = iGuiVideoSettings.getOptionsRowList();
                GuiOptionsRowList.Row row = createRow(100, ((GuiVideoSettings) iGuiVideoSettings).field_146294_l);
                gowl.getOptions().add(1, row);
                return;
            }
            iGuiVideoSettings.getButtonList().add(3, new VertViewDistanceSlider(100, ((((GuiVideoSettings) iGuiVideoSettings).field_146294_l / 2) - 155) + 160, ((((GuiVideoSettings) iGuiVideoSettings).field_146295_m / 6) + (20 * (3 / 2))) - 12));
            List<GuiButton> buttons = iGuiVideoSettings.getButtonList();
            for (int i = 0; i < buttons.size() - 4; i++) {
                GuiButton btn = buttons.get(i);
                int x = ((((GuiVideoSettings) iGuiVideoSettings).field_146294_l / 2) - 155) + ((i % 2) * 160);
                int y = ((((GuiVideoSettings) iGuiVideoSettings).field_146295_m / 6) + (21 * (i / 2))) - 12;
                btn.field_146128_h = x;
                btn.field_146129_i = y;
            }
            for (int i2 = buttons.size() - 4; i2 < buttons.size() - 1; i2++) {
                GuiButton btn2 = buttons.get(i2);
                int minX = (((GuiVideoSettings) iGuiVideoSettings).field_146294_l / 2) - 155;
                int maxX = ((((GuiVideoSettings) iGuiVideoSettings).field_146294_l / 2) - 155) + 160 + btn2.field_146120_f;
                int minXCenter = minX + (100 / 2);
                int maxXCenter = maxX - (100 / 2);
                int x2 = (minXCenter + (((i2 % 3) * (maxXCenter - minXCenter)) / 2)) - (100 / 2);
                int y2 = ((((GuiVideoSettings) iGuiVideoSettings).field_146295_m / 6) + ((21 * (buttons.size() - 4)) / 2)) - 12;
                btn2.field_146128_h = x2;
                btn2.field_146129_i = y2;
                btn2.field_146120_f = 100;
            }
        }
    }

    private GuiOptionsRowList.Row createRow(int buttonId, int width) {
        VertViewDistanceSlider slider = new VertViewDistanceSlider(buttonId, ((width / 2) - 155) + 160, 0);
        return new GuiOptionsRowList.Row(slider, (GuiButton) null);
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/client/ClientEventHandler$VertViewDistanceSlider.class */
    private class VertViewDistanceSlider extends GuiButton {
        private final int MAX_VIEW_DIST;
        private float sliderValue;
        public boolean dragging;

        public VertViewDistanceSlider(int buttonId, int x, int y) {
            super(buttonId, x, y, 150, 20, "");
            this.MAX_VIEW_DIST = CubicChunks.hasOptifine() ? 64 : 32;
            this.sliderValue = MathUtil.unlerp(CubicChunksConfig.verticalCubeLoadDistance, 2L, this.MAX_VIEW_DIST);
            this.field_146126_j = createDisplayString();
        }

        protected int func_146114_a(boolean mouseOver) {
            return 0;
        }

        protected void func_146119_b(Minecraft mc, int mouseX, int mouseY) {
            if (this.field_146125_m) {
                if (this.dragging) {
                    this.sliderValue = (mouseX - (this.field_146128_h + 4)) / (this.field_146120_f - 8);
                    this.sliderValue = MathHelper.func_76131_a(this.sliderValue, 0.0f, 1.0f);
                    CubicChunksConfig.setVerticalViewDistance(Math.round(MathUtil.lerp(this.sliderValue, 2.0f, this.MAX_VIEW_DIST)));
                    this.sliderValue = MathUtil.unlerp(CubicChunksConfig.verticalCubeLoadDistance, 2L, this.MAX_VIEW_DIST);
                    this.field_146126_j = createDisplayString();
                }
                mc.func_110434_K().func_110577_a(field_146122_a);
                GlStateManager.func_179131_c(1.0f, 1.0f, 1.0f, 1.0f);
                func_73729_b(this.field_146128_h + ((int) (this.sliderValue * (this.field_146120_f - 8))), this.field_146129_i, 0, 66, 4, 20);
                func_73729_b(this.field_146128_h + ((int) (this.sliderValue * (this.field_146120_f - 8))) + 4, this.field_146129_i, 196, 66, 4, 20);
            }
        }

        public boolean func_146116_c(Minecraft mc, int mouseX, int mouseY) {
            if (super.func_146116_c(mc, mouseX, mouseY)) {
                this.sliderValue = (mouseX - (this.field_146128_h + 4)) / (this.field_146120_f - 8);
                this.sliderValue = MathHelper.func_76131_a(this.sliderValue, 0.0f, 1.0f);
                CubicChunksConfig.setVerticalViewDistance(Math.round(MathUtil.lerp(this.sliderValue, 2.0f, this.MAX_VIEW_DIST)));
                this.sliderValue = MathUtil.unlerp(CubicChunksConfig.verticalCubeLoadDistance, 2L, this.MAX_VIEW_DIST);
                this.field_146126_j = createDisplayString();
                this.dragging = true;
                return true;
            }
            return false;
        }

        private String createDisplayString() {
            return I18n.func_135052_a("cubicchunks.gui.vertical_cube_load_distance", new Object[]{Integer.valueOf(CubicChunksConfig.verticalCubeLoadDistance)});
        }

        public void func_146118_a(int mouseX, int mouseY) {
            this.dragging = false;
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/client/ClientEventHandler$WorldSelectionCubicChunks.class */
    @Mod.EventBusSubscriber(modid = CubicChunks.MODID, value = {Side.CLIENT})
    public static class WorldSelectionCubicChunks {
        private static final int MAP_TYPE_ID = 5;
        private static final int ALLOW_CHEATS_ID = 6;
        private static final int CUSTOMIZE_ID = 8;
        private static final int MORE_WORLD_OPTIONS = 3;
        private static final int CC_ENABLE_BUTTON_ID = 11;
        private static final List<VanillaCompatibilityGeneratorProviderBase> LIST_OF_GEN_OPTIONS;
        private static int CURRENT_GEN_OPTION;
        static final /* synthetic */ boolean $assertionsDisabled;

        static {
            $assertionsDisabled = !ClientEventHandler.class.desiredAssertionStatus();
            LIST_OF_GEN_OPTIONS = new ArrayList();
            CURRENT_GEN_OPTION = 0;
        }

        @SubscribeEvent
        public static void guiInit(GuiScreenEvent.InitGuiEvent.Post event) {
            GuiCreateWorld gui = event.getGui();
            if (isCreateWorldGui(gui)) {
                init(gui, event.getButtonList());
            }
        }

        private static void init(GuiCreateWorld gui, List<GuiButton> buttons) {
            if (getButton(buttons, CC_ENABLE_BUTTON_ID).isPresent()) {
                return;
            }
            GuiButton enableCC = new GuiButton(CC_ENABLE_BUTTON_ID, 0, 0, 20, 20, "enable");
            enableCC.field_146125_m = false;
            buttons.add(enableCC);
            Optional<GuiButton> customizeButton = getButton(buttons, 8);
            Optional<GuiButton> allowCheats = getButton(buttons, 6);
            customizeButton.ifPresent(b -> {
                allowCheats.ifPresent(c -> {
                    b.field_146129_i = c.field_146129_i - 21;
                    GuiButton mapTypeButton = getButton(buttons, 5).get();
                    enableCC.field_146128_h = c.field_146128_h;
                    enableCC.field_146129_i = b.field_146129_i;
                    enableCC.field_146120_f = c.field_146120_f;
                    enableCC.field_146121_g = c.field_146121_g;
                    enableCC.field_146125_m = mapTypeButton.field_146125_m;
                    refreshText(gui, enableCC);
                });
            });
            LIST_OF_GEN_OPTIONS.addAll(VanillaCompatibilityGeneratorProviderBase.REGISTRY.getValuesCollection());
            VanillaCompatibilityGeneratorProviderBase initialCompatGen = (VanillaCompatibilityGeneratorProviderBase) VanillaCompatibilityGeneratorProviderBase.REGISTRY.getValue(new ResourceLocation(CubicChunksConfig.compatibilityGeneratorType));
            CURRENT_GEN_OPTION = LIST_OF_GEN_OPTIONS.indexOf(initialCompatGen);
            WorldType worldType = WorldType.field_77139_a[((IGuiCreateWorld) gui).getSelectedIndex()];
            if (CURRENT_GEN_OPTION == -1 || !LIST_OF_GEN_OPTIONS.get(CURRENT_GEN_OPTION).supportsWorldType(worldType)) {
                setNextGenOption(gui);
            }
            if (CURRENT_GEN_OPTION == -1) {
                setNextGenOption(gui);
            }
            if (!$assertionsDisabled && CURRENT_GEN_OPTION == -1) {
                throw new AssertionError();
            }
        }

        private static void refreshText(GuiCreateWorld gui, GuiButton enableBtn) {
            String txt;
            if (CubicChunksConfig.forceLoadCubicChunks == CubicChunksConfig.ForceCCMode.NONE) {
                txt = "cubicchunks.gui.worldmenu.cc_disable";
            } else {
                VanillaCompatibilityGeneratorProviderBase provider = (VanillaCompatibilityGeneratorProviderBase) VanillaCompatibilityGeneratorProviderBase.REGISTRY.getValue(new ResourceLocation(CubicChunksConfig.compatibilityGeneratorType));
                txt = provider.getUnlocalizedName();
            }
            enableBtn.field_146126_j = I18n.func_135052_a(txt, new Object[0]);
        }

        @SubscribeEvent
        public static void actionPerformed(GuiScreenEvent.ActionPerformedEvent.Post event) {
            GuiCreateWorld gui = event.getGui();
            GuiButton button = event.getButton();
            if (isCreateWorldGui(gui)) {
                switch (button.field_146127_k) {
                    case 3:
                        init(gui, event.getButtonList());
                        break;
                    case 5:
                        break;
                    case CC_ENABLE_BUTTON_ID /* 11 */:
                        setNextGenOption(gui);
                        refreshText(gui, button);
                        return;
                    default:
                        return;
                }
                GuiButton enableCC = null;
                GuiButton mapType = null;
                for (GuiButton b : event.getButtonList()) {
                    if (b.field_146127_k == CC_ENABLE_BUTTON_ID) {
                        enableCC = b;
                    } else if (b.field_146127_k == 5) {
                        mapType = b;
                    }
                }
                if (!$assertionsDisabled && enableCC == null) {
                    throw new AssertionError();
                }
                boolean isCubicChunksType = WorldType.field_77139_a[((IGuiCreateWorld) gui).getSelectedIndex()] instanceof ICubicWorldType;
                enableCC.field_146125_m = (mapType == null || isCubicChunksType || !mapType.field_146125_m) ? false : true;
            }
        }

        private static void setNextGenOption(GuiCreateWorld gui) {
            CURRENT_GEN_OPTION++;
            if (CURRENT_GEN_OPTION >= LIST_OF_GEN_OPTIONS.size()) {
                CubicChunksConfig.disableCubicChunks();
                CURRENT_GEN_OPTION = -1;
                return;
            }
            CubicChunksConfig.setGenerator(LIST_OF_GEN_OPTIONS.get(CURRENT_GEN_OPTION).getRegistryName());
            WorldType worldType = WorldType.field_77139_a[((IGuiCreateWorld) gui).getSelectedIndex()];
            while (CURRENT_GEN_OPTION != -1 && !LIST_OF_GEN_OPTIONS.get(CURRENT_GEN_OPTION).supportsWorldType(worldType)) {
                CURRENT_GEN_OPTION++;
                if (CURRENT_GEN_OPTION >= LIST_OF_GEN_OPTIONS.size()) {
                    CubicChunksConfig.disableCubicChunks();
                    CURRENT_GEN_OPTION = -1;
                } else {
                    CubicChunksConfig.setGenerator(LIST_OF_GEN_OPTIONS.get(CURRENT_GEN_OPTION).getRegistryName());
                }
            }
        }

        private static boolean isCreateWorldGui(GuiScreen gui) {
            return gui instanceof GuiCreateWorld;
        }

        private static Optional<GuiButton> getButton(List<GuiButton> buttons, int id) {
            return buttons.stream().filter(b -> {
                return b.field_146127_k == id;
            }).findFirst();
        }
    }
}
