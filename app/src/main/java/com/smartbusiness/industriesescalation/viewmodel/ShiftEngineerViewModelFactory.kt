import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.smartbusiness.industriesescalation.data.AppDatabase
import com.smartbusiness.industriesescalation.viewmodel.ShiftEngineerViewModel

class ShiftEngineerViewModelFactory(
    private val db: AppDatabase,
    private val engineerId: String // Pass ID
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ShiftEngineerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ShiftEngineerViewModel(db, engineerId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
