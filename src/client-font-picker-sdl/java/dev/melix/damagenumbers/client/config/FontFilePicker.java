package dev.melix.damagenumbers.client.config;

import net.minecraft.client.Minecraft;
import org.lwjgl.sdl.SDLDialog;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDL_DialogFileCallback;
import org.lwjgl.sdl.SDL_DialogFileFilter;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.ByteBuffer;
import java.util.function.Consumer;

final class FontFilePicker {
    private static final Logger LOGGER = LoggerFactory.getLogger("damage-numbers/fonts");

    private FontFilePicker() {
    }

    static void open(Minecraft minecraft, Consumer<String> onSelected) {
        minecraft.execute(() -> {
            FontDialog callback = new FontDialog(onSelected);
            try {
                SDLDialog.SDL_ShowOpenFileDialog(callback, 0L, minecraft.getWindow().handle(),
                        callback.filters, (ByteBuffer) null, false);
            } catch (RuntimeException exception) {
                callback.release();
                LOGGER.warn("Could not open custom font dialog", exception);
            }
        });
    }

    /** SDL retains the callback and filters until the asynchronous native dialog closes. */
    private static final class FontDialog extends SDL_DialogFileCallback {
        private final Consumer<String> onSelected;
        private final ByteBuffer name = MemoryUtil.memUTF8("TTF / OTF fonts");
        private final ByteBuffer pattern = MemoryUtil.memUTF8("ttf;otf");
        private final SDL_DialogFileFilter.Buffer filters = SDL_DialogFileFilter.calloc(1);

        private FontDialog(Consumer<String> onSelected) {
            this.onSelected = onSelected;
            filters.get(0).set(name, pattern);
        }

        @Override
        public void invoke(long userdata, long filelist, int filter) {
            try {
                if (filelist == 0L) {
                    LOGGER.warn("Could not select custom font: {}", SDLError.SDL_GetError());
                    return;
                }
                long selected = MemoryUtil.memGetAddress(filelist);
                if (selected != 0L) {
                    onSelected.accept(MemoryUtil.memUTF8(selected));
                }
            } catch (RuntimeException exception) {
                LOGGER.warn("Could not handle custom font selection", exception);
            } finally {
                release();
            }
        }

        private void release() {
            filters.free();
            MemoryUtil.memFree(pattern);
            MemoryUtil.memFree(name);
            free();
        }
    }
}
