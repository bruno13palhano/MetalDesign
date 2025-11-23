package com.bruno13palhano.metaldesign.ui.cost

import com.bruno13palhano.metaldesign.ui.factory.AssistedViewModelFactory
import dagger.assisted.AssistedFactory

@AssistedFactory
interface CostSummaryViewModelFactory :
    AssistedViewModelFactory<CostSummaryState, CostSummaryViewModel>
