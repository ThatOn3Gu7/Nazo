package quiz.thaton3app.nazo.ui.mode

/** The packaged source a mode can use with no network or AI provider. */
enum class LocalPlaySource {
    BuiltInQuestionBank,
}

/** How a mode behaves when the app is online. */
enum class OnlineProviderPolicy {
    /** AI generation is required while online; Offline mode can still use [OfflineCapability.localSource]. */
    Required,

    /** Prefer AI when configured, otherwise start immediately from [OfflineCapability.localSource]. */
    PreferAiWithLocalFallback,

    /** Never generate this mode; its packaged source is authoritative online and offline. */
    AlwaysLocal,
}

/** One declaration of a Home mode's network, provider, and packaged-content contract. */
data class OfflineCapability(
    val localSource: LocalPlaySource?,
    val onlineProviderPolicy: OnlineProviderPolicy,
) {
    val worksOffline: Boolean get() = localSource != null
}

/** The only launch routes Home and app orchestration need to reason about. */
enum class ModeLaunchRoute {
    Local,
    Ai,
    NeedsConnection,
    NeedsProvider,
}

/** Resolves one mode through its declared capability instead of mode-specific condition chains. */
fun NazoMode.resolveLaunchRoute(
    offlineMode: Boolean,
    networkAvailable: Boolean,
    providerReady: Boolean,
): ModeLaunchRoute {
    val capability = offlineCapability
    if (offlineMode || !networkAvailable) {
        return if (capability.worksOffline) {
            ModeLaunchRoute.Local
        } else {
            ModeLaunchRoute.NeedsConnection
        }
    }
    return when (capability.onlineProviderPolicy) {
        OnlineProviderPolicy.AlwaysLocal -> {
            if (capability.worksOffline) ModeLaunchRoute.Local else ModeLaunchRoute.NeedsConnection
        }
        OnlineProviderPolicy.Required -> {
            if (providerReady) ModeLaunchRoute.Ai else ModeLaunchRoute.NeedsProvider
        }
        OnlineProviderPolicy.PreferAiWithLocalFallback -> {
            when {
                providerReady -> ModeLaunchRoute.Ai
                capability.worksOffline -> ModeLaunchRoute.Local
                else -> ModeLaunchRoute.NeedsProvider
            }
        }
    }
}
