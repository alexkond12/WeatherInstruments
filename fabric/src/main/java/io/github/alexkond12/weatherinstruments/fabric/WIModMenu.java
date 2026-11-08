package io.github.alexkond12.weatherinstruments.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import io.github.alexkond12.weatherinstruments.client.screen.ClientConfigScreen;

/** Mod Menu (optional): the mod list's config button opens the client config screen. */
public final class WIModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ClientConfigScreen::new;
    }
}
