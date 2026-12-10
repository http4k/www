package boxoffice

import boxoffice.domain.ShowTitle

val SHOW = ShowTitle.of("Midnight Owls")

// region contract
interface BoxOfficeContract :
    SeatingContract,
    CheckoutContract
// endregion contract
