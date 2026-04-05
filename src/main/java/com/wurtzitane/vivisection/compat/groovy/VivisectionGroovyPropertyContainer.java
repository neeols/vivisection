package com.wurtzitane.vivisection.compat.groovy;

import com.cleanroommc.groovyscript.compat.mods.GroovyPropertyContainer;

public final class VivisectionGroovyPropertyContainer extends GroovyPropertyContainer {

    public final VivisectionGroovyApis.ConfigApi config = new VivisectionGroovyApis.ConfigApi();
    public final VivisectionGroovyApis.RegistriesApi registries = new VivisectionGroovyApis.RegistriesApi();
    public final VivisectionGroovyApis.StorageApi storage = new VivisectionGroovyApis.StorageApi();
    public final VivisectionGroovyApis.DoctorApi doctor = new VivisectionGroovyApis.DoctorApi();
    public final VivisectionGroovyApis.CallbacksApi callbacks = new VivisectionGroovyApis.CallbacksApi();
    public final VivisectionGroovyApis.AdvancementsApi advancements = new VivisectionGroovyApis.AdvancementsApi();
    public final VivisectionGroovyApis.CorpsesApi corpses = new VivisectionGroovyApis.CorpsesApi();

    public VivisectionGroovyPropertyContainer() {
        addPropertyFieldsOf(this, true);
    }
}
