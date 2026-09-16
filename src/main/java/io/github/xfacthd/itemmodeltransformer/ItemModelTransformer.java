package io.github.xfacthd.itemmodeltransformer;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.xfacthd.itemmodeltransformer.screen.TransformOverlay;
import io.github.xfacthd.itemmodeltransformer.util.TransformerKeyConflictContext;
import io.github.xfacthd.itemmodeltransformer.util.Utils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.Lazy;
import org.lwjgl.sdl.SDLScancode;

@Mod(value = ItemModelTransformer.MOD_ID, dist = Dist.CLIENT)
@SuppressWarnings("UtilityClassWithPublicConstructor")
public final class ItemModelTransformer {
    public static final String MOD_ID = "itemmodeltransformer";
    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Utils.rl("main"));
    private static final String KEY_NAME_PREFIX = "key." + MOD_ID + ".";
    private static final Lazy<KeyMapping> KEY_TOGGLE_TRANSFORMER = makeKeybind("toggle", InputConstants.KEY_I, false, false);
    public static final Lazy<KeyMapping> KEY_PREV_CATEGORY = makeKeybind("prev_category", InputConstants.KEY_UP, true, false);
    public static final Lazy<KeyMapping> KEY_NEXT_CATEGORY = makeKeybind("next_category", InputConstants.KEY_DOWN, true, false);
    public static final Lazy<KeyMapping> KEY_PREV_ELEMENT = makeKeybind("prev_element", InputConstants.KEY_LEFT, true, false);
    public static final Lazy<KeyMapping> KEY_NEXT_ELEMENT = makeKeybind("next_element", InputConstants.KEY_RIGHT, true, false);
    public static final Lazy<KeyMapping> KEY_DECREMENT = makeKeybind("decrement", SDLScancode.SDL_SCANCODE_KP_MINUS, true, true);
    public static final Lazy<KeyMapping> KEY_INCREMENT = makeKeybind("increment", SDLScancode.SDL_SCANCODE_KP_PLUS, true, true);
    public static final Lazy<KeyMapping> KEY_CLEAR = makeKeybind("clear", InputConstants.KEY_C, true, true);
    public static final Lazy<KeyMapping> KEY_LOAD = makeKeybind("load", InputConstants.KEY_L, true, true);
    public static final Lazy<KeyMapping> KEY_PRINT_JSON = makeKeybind("print_json", InputConstants.KEY_P, true, false);
    public static final Lazy<KeyMapping> KEY_PRINT_DATAGEN = makeKeybind("print_datagen", InputConstants.KEY_G, true, false);
    public static final Lazy<KeyMapping> KEY_TOGGLE_USAGE = makeKeybind("toggle_usage", InputConstants.KEY_H, true, false);

    public ItemModelTransformer(IEventBus modBus) {
        modBus.addListener(ItemModelTransformer::onRegisterKeyMappings);
        modBus.addListener(ItemModelTransformer::onRegisterGuiOverlays);

        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, ItemModelTransformer::onClientTick);
    }

    private static void onRegisterKeyMappings(final RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);

        event.register(KEY_TOGGLE_TRANSFORMER.get());
        event.register(KEY_PREV_CATEGORY.get());
        event.register(KEY_NEXT_CATEGORY.get());
        event.register(KEY_PREV_ELEMENT.get());
        event.register(KEY_NEXT_ELEMENT.get());
        event.register(KEY_DECREMENT.get());
        event.register(KEY_INCREMENT.get());
        event.register(KEY_CLEAR.get());
        event.register(KEY_LOAD.get());
        event.register(KEY_PRINT_JSON.get());
        event.register(KEY_PRINT_DATAGEN.get());
        event.register(KEY_TOGGLE_USAGE.get());
    }

    private static void onRegisterGuiOverlays(final RegisterGuiLayersEvent event) {
        event.registerAboveAll(Utils.rl("transform_editor"), new TransformOverlay());
    }

    private static void onClientTick(final ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }

        if (KEY_TOGGLE_TRANSFORMER.get().consumeClick()) {
            TransformOverlay.toggleEnabled();
        }
        TransformOverlay.handleInput();
    }

    private static Lazy<KeyMapping> makeKeybind(String name, int key, boolean useConflictCtx, boolean usesModifiers) {
        return Lazy.of(() -> {
            KeyMapping keybind = new KeyMapping(KEY_NAME_PREFIX + name, key, CATEGORY);
            if (useConflictCtx) {
                if (usesModifiers) {
                    keybind.setKeyConflictContext(TransformerKeyConflictContext.INSTANCE_MODIFIERS);
                } else {
                    keybind.setKeyConflictContext(TransformerKeyConflictContext.INSTANCE);
                }
            }
            return keybind;
        });
    }
}
