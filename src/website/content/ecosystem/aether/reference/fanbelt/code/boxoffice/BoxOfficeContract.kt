package content.ecosystem.aether.reference.fanbelt.code.boxoffice

import content.ecosystem.aether.reference.fanbelt.code.boxoffice.domain.ShowTitle

val SHOW = ShowTitle.of("Midnight Owls")

// region contract
interface BoxOfficeContract :
    SeatingContract,
    CheckoutContract
// endregion contract
