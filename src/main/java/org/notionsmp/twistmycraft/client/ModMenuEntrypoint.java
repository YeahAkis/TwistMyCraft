package org.notionsmp.twistmycraft.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import org.notionsmp.twistmycraft.client.config.StreamerConfigScreen;

public class ModMenuEntrypoint implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return StreamerConfigScreen::new;
    }
}

