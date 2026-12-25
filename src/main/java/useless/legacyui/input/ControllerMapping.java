package useless.legacyui.input;

import com.github.zarzelcow.legacylwjgl3.implementation.glfw.GLFWKeyboardImplementation;

import net.minecraft.client.input.InputDevice;
import net.minecraft.client.input.controller.Button;
import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.client.input.glfw.GlfwGamepad;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.OptionString;
import net.minecraft.core.lang.I18n;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.glfw.GLFWMouseButtonCallback;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;

import useless.legacyui.LegacyUI;
import useless.legacyui.controller.ControllerActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class ControllerMapping {
    public static final int NONE = -1;
    private static final int DEFAULT = -2;
    public static final int BIND = -3;
    public static final int KEY_OFFSET = 1000;
    private static final ControllerMapping.Physical[] PHYSICAL =
            ControllerMapping.Physical.values();
    public static final OptionString MAPPING =
            (OptionString)
                    GameSettings.register(new OptionString("legacyui.controllerMapping", ""));
    private static final int[] custom = new int[PHYSICAL.length];
    private static final String[] bindIds = new String[PHYSICAL.length];
    private static final Map<String, KeyBinding> keyBindings = new LinkedHashMap<>();
    private static final Map<String, String> keyBindingLabels = new HashMap<>();
    private static String parsedFrom = null;
    private static final Map<Button, ControllerMapping.Physical> functions = new WeakHashMap<>();
    private static final Map<Button, ControllerInput> owners = new WeakHashMap<>();
    private static final Map<ControllerInput, int[]> heldKeys = new WeakHashMap<>();
    private static boolean capturing = false;
    private static int[] glfwKeys = null;

    private ControllerMapping() {}

    public static void init() {}

    public static void setCapturing(boolean value) {
        capturing = value;
    }

    public static boolean isCapturing() {
        return capturing;
    }

    private static void parse() {
        String value = MAPPING.value == null ? "" : (String) MAPPING.value;
        if (!value.equals(parsedFrom)) {
            parsedFrom = value;
            Arrays.fill(custom, -2);

            for (String part : value.split(";")) {
                int equals = part.indexOf(61);
                if (equals >= 0) {
                    try {
                        ControllerMapping.Physical button =
                                ControllerMapping.Physical.valueOf(part.substring(0, equals));
                        String target = part.substring(equals + 1);
                        if (target.startsWith("bind:")) {
                            custom[button.ordinal()] = -3;
                            bindIds[button.ordinal()] = target.substring(5);
                        } else if (target.equals("none")) {
                            custom[button.ordinal()] = -1;
                        } else if (target.startsWith("key")) {
                            custom[button.ordinal()] = 1000 + Integer.parseInt(target.substring(3));
                        } else {
                            custom[button.ordinal()] =
                                    ControllerMapping.Physical.valueOf(target).ordinal();
                        }
                    } catch (IllegalArgumentException var8) {
                    }
                }
            }
        }
    }

    private static void save() {
        StringBuilder builder = new StringBuilder();

        for (ControllerMapping.Physical button : PHYSICAL) {
            int target = custom[button.ordinal()];
            if (target != -2) {
                if (builder.length() > 0) {
                    builder.append(';');
                }

                builder.append(button.name()).append('=');
                if (target == -3) {
                    builder.append("bind:").append(bindIds[button.ordinal()]);
                } else if (target == -1) {
                    builder.append("none");
                } else if (target >= 1000) {
                    builder.append("key").append(target - 1000);
                } else {
                    builder.append(PHYSICAL[target].name());
                }
            }
        }

        MAPPING.set(builder.toString());
        parsedFrom = (String) MAPPING.value;
        GameSettings.saveOptions();
    }

    public static int defaultTarget(ControllerMapping.Physical button) {
        switch (button) {
            case A:
                return ((Boolean) GameSettings.CONTROLLER_SWAP_AB.value
                                ? ControllerMapping.Physical.B
                                : ControllerMapping.Physical.A)
                        .ordinal();
            case B:
                return ((Boolean) GameSettings.CONTROLLER_SWAP_AB.value
                                ? ControllerMapping.Physical.A
                                : ControllerMapping.Physical.B)
                        .ordinal();
            case X:
                return ((Boolean) GameSettings.CONTROLLER_SWAP_XY.value
                                ? ControllerMapping.Physical.Y
                                : ControllerMapping.Physical.X)
                        .ordinal();
            case Y:
                return ((Boolean) GameSettings.CONTROLLER_SWAP_XY.value
                                ? ControllerMapping.Physical.X
                                : ControllerMapping.Physical.Y)
                        .ordinal();
            case LB:
                return ((Boolean) GameSettings.CONTROLLER_SWAP_SHOULDER_BUTTONS.value
                                ? ControllerMapping.Physical.RB
                                : ControllerMapping.Physical.LB)
                        .ordinal();
            case RB:
                return ((Boolean) GameSettings.CONTROLLER_SWAP_SHOULDER_BUTTONS.value
                                ? ControllerMapping.Physical.LB
                                : ControllerMapping.Physical.RB)
                        .ordinal();
            default:
                return button.ordinal();
        }
    }

    public static int getTarget(ControllerMapping.Physical button) {
        parse();
        int target = custom[button.ordinal()];
        return target == -2 ? defaultTarget(button) : target;
    }

    public static boolean isCustomized(ControllerMapping.Physical button) {
        parse();
        return custom[button.ordinal()] != -2;
    }

    public static void setTarget(ControllerMapping.Physical button, int target) {
        parse();
        custom[button.ordinal()] = target == defaultTarget(button) ? -2 : target;
        save();
    }

    public static void reset(ControllerMapping.Physical button) {
        parse();
        custom[button.ordinal()] = -2;
        save();
    }

    public static void resetAll() {
        parse();
        Arrays.fill(custom, -2);
        save();
    }

    public static void registerKeyBinding(KeyBinding keyBinding, String labelKey) {
        keyBindings.put(keyBinding.getId(), keyBinding);
        if (labelKey != null) {
            keyBindingLabels.put(keyBinding.getId(), labelKey);
        }
    }

    public static void bindToKeyBinding(ControllerMapping.Physical button, KeyBinding keyBinding) {
        parse();
        custom[button.ordinal()] = -3;
        bindIds[button.ordinal()] = keyBinding.getId();
        save();
    }

    public static List<ControllerMapping.Physical> buttonsFor(KeyBinding keyBinding) {
        parse();
        List<ControllerMapping.Physical> buttons = new ArrayList<>();

        for (ControllerMapping.Physical button : PHYSICAL) {
            if (custom[button.ordinal()] == -3
                    && keyBinding.getId().equals(bindIds[button.ordinal()])) {
                buttons.add(button);
            }
        }

        return buttons;
    }

    public static boolean clearKeyBinding(KeyBinding keyBinding) {
        List<ControllerMapping.Physical> buttons = buttonsFor(keyBinding);

        for (ControllerMapping.Physical button : buttons) {
            custom[button.ordinal()] = -2;
        }

        if (!buttons.isEmpty()) {
            save();
        }

        return !buttons.isEmpty();
    }

    public static String describe(ControllerMapping.Physical button) {
        int target = getTarget(button);
        if (target == -3) {
            String id = bindIds[button.ordinal()];
            String label = keyBindingLabels.get(id);
            return I18n.getInstance().translateKey(label != null ? label : id);
        } else {
            return describeTarget(target);
        }
    }

    public static String describeTarget(int target) {
        if (target == -1) {
            return I18n.getInstance().translateKey("legacyui.controllerMapping.none");
        } else if (target >= 1000) {
            String name = Keyboard.getKeyName(target - 1000);
            return I18n.getInstance().translateKey("legacyui.controllerMapping.key")
                    + " "
                    + (name == null ? "?" : name);
        } else {
            return PHYSICAL[target].translatedName();
        }
    }

    public static void register(ControllerInput controller) {
        register(controller, controller.buttonA, ControllerMapping.Physical.A);
        register(controller, controller.buttonB, ControllerMapping.Physical.B);
        register(controller, controller.buttonX, ControllerMapping.Physical.X);
        register(controller, controller.buttonY, ControllerMapping.Physical.Y);
        register(controller, controller.buttonLeftShoulder, ControllerMapping.Physical.LB);
        register(controller, controller.buttonRightShoulder, ControllerMapping.Physical.RB);
        register(controller, controller.buttonLeftTrigger, ControllerMapping.Physical.LT);
        register(controller, controller.buttonRightTrigger, ControllerMapping.Physical.RT);
        register(controller, controller.buttonBack, ControllerMapping.Physical.BACK);
        register(controller, controller.buttonStart, ControllerMapping.Physical.START);
        register(controller, controller.joyLeft.getButton(), ControllerMapping.Physical.L3);
        register(controller, controller.joyRight.getButton(), ControllerMapping.Physical.R3);
        register(controller, controller.digitalPad.up, ControllerMapping.Physical.DPAD_UP);
        register(controller, controller.digitalPad.down, ControllerMapping.Physical.DPAD_DOWN);
        register(controller, controller.digitalPad.left, ControllerMapping.Physical.DPAD_LEFT);
        register(controller, controller.digitalPad.right, ControllerMapping.Physical.DPAD_RIGHT);
    }

    private static void register(
            ControllerInput controller, Object button, ControllerMapping.Physical function) {
        if (button instanceof Button) {
            functions.put((Button) button, function);
            owners.put((Button) button, controller);
        }
    }

    public static Boolean isPressed(Button button) {
        ControllerMapping.Physical function = functions.get(button);
        ControllerInput controller = owners.get(button);
        if (function != null && controller != null) {
            GlfwGamepad pad = controller.getController();
            if (pad == null) {
                return null;
            } else {
                for (ControllerMapping.Physical physical : PHYSICAL) {
                    if (getTarget(physical) == function.ordinal() && physical.read(pad)) {
                        return true;
                    }
                }

                return false;
            }
        } else {
            return null;
        }
    }

    public static void updateKeys(ControllerInput controller) {
        GlfwGamepad pad = controller.getController();
        if (pad != null) {
            int[] held = heldKeys.computeIfAbsent(controller, c -> new int[PHYSICAL.length]);

            for (ControllerMapping.Physical physical : PHYSICAL) {
                boolean down = physical.read(pad);
                if (down) {
                    ControllerActivity.markActive();
                }

                int key = !isCapturing() && down ? inputFor(physical) : 0;
                int previous = held[physical.ordinal()];
                if (key != previous) {
                    if (previous != 0) {
                        send(previous, false);
                    }

                    if (key != 0) {
                        send(key, true);
                    }

                    held[physical.ordinal()] = key;
                }
            }
        }
    }

    private static int inputFor(ControllerMapping.Physical physical) {
        int target = getTarget(physical);
        if (target >= 1000) {
            return target - 1000;
        } else if (target != -3) {
            return 0;
        } else {
            KeyBinding binding = keyBindings.get(bindIds[physical.ordinal()]);
            if (binding != null && binding.isBound()) {
                if (binding.getInputDevice() == InputDevice.keyboard) {
                    return binding.getKeyCode();
                } else {
                    return binding.getInputDevice() == InputDevice.mouse
                            ? -(binding.getKeyCode() + 1)
                            : 0;
                }
            } else {
                return 0;
            }
        }
    }

    private static void send(int input, boolean down) {
        if (input > 0) {
            sendKey(input, down);
        } else {
            sendMouseButton(-input - 1, down);
        }
    }

    private static void sendMouseButton(int button, boolean down) {
        try {
            long window = Display.getHandle();
            GLFWMouseButtonCallback callback = GLFW.glfwSetMouseButtonCallback(window, null);
            GLFW.glfwSetMouseButtonCallback(window, callback);
            if (callback != null) {
                callback.invoke(window, button, down ? 1 : 0, 0);
            }
        } catch (Exception var5) {
            LegacyUI.LOGGER.warn("Could not send the mapped mouse button", var5);
        }
    }

    private static void sendKey(int lwjglKey, boolean down) {
        int glfwKey = toGlfwKey(lwjglKey);
        if (glfwKey >= 0) {
            try {
                long window = Display.getHandle();
                GLFWKeyCallback callback = GLFW.glfwSetKeyCallback(window, null);
                GLFW.glfwSetKeyCallback(window, callback);
                if (callback != null) {
                    callback.invoke(window, glfwKey, 0, down ? 1 : 0, 0);
                }
            } catch (Exception var6) {
                LegacyUI.LOGGER.warn("Could not send the mapped key", var6);
            }
        }
    }

    private static int toGlfwKey(int lwjglKey) {
        if (glfwKeys == null) {
            glfwKeys = new int[349];
            Arrays.fill(glfwKeys, -1);

            for (int glfw = 348; glfw >= 32; glfw--) {
                int lwjgl = GLFWKeyboardImplementation.translateKeyFromGLFW(glfw);
                if (lwjgl > 0 && lwjgl < glfwKeys.length) {
                    glfwKeys[lwjgl] = glfw;
                }
            }
        }

        return lwjglKey > 0 && lwjglKey < glfwKeys.length ? glfwKeys[lwjglKey] : -1;
    }

    public static enum Physical {
        A(0, false),
        B(1, false),
        X(2, false),
        Y(3, false),
        LB(4, false),
        RB(5, false),
        LT(4, true),
        RT(5, true),
        BACK(6, false),
        START(7, false),
        L3(9, false),
        R3(10, false),
        DPAD_UP(11, false),
        DPAD_DOWN(13, false),
        DPAD_LEFT(14, false),
        DPAD_RIGHT(12, false);

        public final int index;
        public final boolean axis;

        private Physical(int index, boolean axis) {
            this.index = index;
            this.axis = axis;
        }

        public boolean read(GlfwGamepad pad) {
            return this.axis
                    ? pad.getAxisValue(this.index) > 0.5F
                    : pad.isButtonPressed(this.index);
        }

        public String translatedName() {
            return I18n.getInstance()
                    .translateKey("legacyui.controllerMapping.button." + this.name().toLowerCase());
        }
    }
}
