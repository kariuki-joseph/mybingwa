import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.bingwahybrid.ui.components.FilterChips
import com.example.bingwahybrid.ui.components.StatisticsBox
import com.example.bingwahybrid.ui.components.TransactionList
import com.example.bingwahybrid.ui.screens.DrawerScaffoldScreen
import com.example.bingwahybrid.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier
) {
    DrawerScaffoldScreen(
        navController = navController,
        topBarTitle = "Home"
    ) {
        val transactions = viewModel.transactionsWithDetails.collectAsState().value
        Column {
            Row(
                modifier = Modifier
                   .fillMaxWidth()
                   .padding(8.dp),
               horizontalArrangement = Arrangement.SpaceAround,
           ) {
               StatisticsBox(label = "Transactions", value = "86")
               StatisticsBox(label = "Airtime Balance", value = "10,000")
           }
            FilterChips(viewModel = viewModel)
            Spacer(modifier = Modifier.height(16.dp))
            TransactionList(transactions = transactions)
        }
    }
}