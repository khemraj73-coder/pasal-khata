// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.pasalkhata
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import io.github.khemraj73coder.pasalkhata.data.*
import io.github.khemraj73coder.pasalkhata.core.Money
import io.github.khemraj73coder.pasalkhata.core.NepaliNumbers
class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val dao=AppDatabase.get(this).dao()
  setContent{MaterialTheme{
   val parties by dao.parties().collectAsState(initial=emptyList())
   var name by remember{mutableStateOf("")};var amount by remember{mutableStateOf("")};var selected by remember{mutableStateOf<PartyEntity?>(null)}
   var showAdd by remember{mutableStateOf(false)};var type by remember{mutableStateOf("CUSTOMER")};var kind by remember{mutableStateOf("CREDIT_GIVEN")}
   val scope=rememberCoroutineScope()
   Column(Modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
    Text("पसल खाता",style=MaterialTheme.typography.headlineMedium)
    Text("अफलाइन उधारो र नगद हिसाब")
    Button(onClick={showAdd=true},modifier=Modifier.fillMaxWidth()){Text("+ पार्टी थप्नुहोस्")}
    LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){items(parties){p->Card(Modifier.fillMaxWidth().clickable{selected=p}){Column(Modifier.padding(14.dp)){Text(p.name,style=MaterialTheme.typography.titleMedium);Text(if(p.type=="CUSTOMER")"ग्राहक" else "आपूर्तिकर्ता")}}}}
    selected?.let{party->
     Text("${party.name} — कारोबार")
     Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
      Button(onClick={kind=if(party.type=="CUSTOMER")"CREDIT_GIVEN" else "CREDIT_RECEIVED"}){Text(if(party.type=="CUSTOMER")"उधारो दिएँ" else "उधारो पाएँ")}
      OutlinedButton(onClick={kind=if(party.type=="CUSTOMER")"PAYMENT_RECEIVED" else "PAYMENT_MADE"}){Text(if(party.type=="CUSTOMER")"पैसा पाएँ" else "पैसा तिरेँ")}
     }
     OutlinedTextField(amount,{amount=it},label={Text("रकम (रु.)")})
     Button(enabled=amount.isNotBlank(),onClick={runCatching{Money.fromRupees(amount)}.getOrNull()?.let{m->scope.launch{dao.addEntry(EntryEntity(partyId=party.id,amountPaisa=m.paisa,kind=kind));amount="";selected=null}}}){Text("सुरक्षित गर्नुहोस्")}
    }
   }
   if(showAdd)AlertDialog(onDismissRequest={showAdd=false},title={Text("नयाँ पार्टी")},text={
    Column{
     OutlinedTextField(name,{name=it},label={Text("नाम")})
     Row{TextButton(onClick={type="CUSTOMER"}){Text("ग्राहक")};TextButton(onClick={type="SUPPLIER"}){Text("आपूर्तिकर्ता")}}
     Button(onClick={ {scope.launch{if(name.isNotBlank())dao.addParty(PartyEntity(name=name,type=type));name="";showAdd=false}} }){Text("थप्नुहोस्")}
    }
   },confirmButton={TextButton(onClick={showAdd=false}){Text("बन्द")}})
  }}
 }
}
