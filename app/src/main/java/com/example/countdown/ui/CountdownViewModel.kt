package com.example.countdown.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.countdown.data.CountdownItem
import com.example.countdown.data.CountdownStorage
import com.example.countdown.data.calculateDaysLeft
import com.example.countdown.widget.CountdownWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CountdownViewModel(application: Application) : AndroidViewModel(application) {
    private val _items = MutableStateFlow(sortByDate(CountdownStorage.read(application)))
    val items: StateFlow<List<CountdownItem>> = _items

    fun refresh() {
        _items.value = sortByDate(CountdownStorage.read(getApplication()))
    }

    fun save(items: List<CountdownItem>) {
        viewModelScope.launch {
            val sorted = sortByDate(items)
            CountdownStorage.write(getApplication(), sorted)
            _items.value = sorted
            CountdownWidgetProvider.triggerUpdate(getApplication())
        }
    }

    private fun sortByDate(items: List<CountdownItem>): List<CountdownItem> {
        return items.sortedBy { calculateDaysLeft(it.targetDate) }
    }
}
