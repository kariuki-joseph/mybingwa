import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.bingwahybrid.ui.components.FilterChips
import com.example.bingwahybrid.ui.components.StatisticsBox
import com.example.bingwahybrid.ui.components.TransactionList
import com.example.bingwahybrid.ui.screens.DrawerScaffoldScreen
import com.example.bingwahybrid.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val viewModel: HomeViewModel = hiltViewModel()

    DrawerScaffoldScreen(
        navController = navController,
        topBarTitle = "Good Morning, Sam"
    ) {
        val transactions by viewModel.transactionsWithDetails.collectAsState()

        LaunchedEffect(Unit) {
            viewModel.loadTransactionsWithDetails()
        }

        Column {
            Row(
                modifier = Modifier
                   .fillMaxWidth()
                   .padding(8.dp),
               horizontalArrangement = Arrangement.SpaceAround,
           ) {
               StatisticsBox(label = "Transactions", value = transactions.size.toString())
               StatisticsBox(label = "Airtime Balance", value = "10,000")
           }
            FilterChips(viewModel = viewModel)
            Spacer(modifier = Modifier.height(16.dp))
            TransactionList(transactions = transactions)
        }
    }
}