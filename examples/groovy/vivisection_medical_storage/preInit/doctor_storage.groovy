mods.vivisection.config.set('debug.logGroovyBridge', true)
mods.vivisection.config.set('debug.logDoctorTrades', true)
mods.vivisection.config.set('doctor.enableTreasureBookOffers', false)

mods.vivisection.storage.allowFridgeItem('minecraft:golden_apple')
mods.vivisection.storage.allowFreezerItem('minecraft:golden_apple')

mods.vivisection.registries.registerPreservationProfile(
    'vivisection:golden_apple_chilled',
    96000L,
    null,
    0,
    false,
    true,
    true
)

mods.vivisection.doctor.registerSell(
    'doctor',
    2,
    'minecraft:golden_apple',
    1,
    12,
    4,
    2
)
