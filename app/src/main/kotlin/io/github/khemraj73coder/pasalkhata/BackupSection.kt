// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.pasalkhata

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import io.github.khemraj73coder.pasalkhata.data.AppDatabase
import io.github.khemraj73coder.pasalkhata.data.BackupManager
import kotlinx.coroutines.launch

private enum class PasswordAction{EXPORT,RESTORE}

@Composable
fun BackupSection(modifier:Modifier=Modifier){
 val context=LocalContext.current
 val db=AppDatabase.get(context)
 val scope=rememberCoroutineScope()
 var passwordAction by remember{mutableStateOf<PasswordAction?>(null)}
 var pendingUri by remember{mutableStateOf<Uri?>(null)}
 var pendingPassword by rememberSaveable{mutableStateOf("")}
 var dialogPassword by rememberSaveable{mutableStateOf("")}
 var busy by remember{mutableStateOf(false)}
 var message by remember{mutableStateOf<String?>(null)}
 var confirmDelete by remember{mutableStateOf(false)}
 var expanded by rememberSaveable{mutableStateOf(false)}

 fun finish(result:Result<*>){result.onFailure{message=it.message?:it::class.java.simpleName};busy=false}

 val exportLauncher=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(BackupManager.MIME)){uri->
  val pass=pendingPassword
  pendingPassword=""
  if(uri!=null&&pass.isNotEmpty()){
   busy=true
   scope.launch{
    val result=runCatching{BackupManager.export(context,db,uri,pass.toCharArray())}
    result.onSuccess{message="ब्याकअप सुरक्षित भयो (${it.parties.size} पार्टी, ${it.entries.size} कारोबार)"}
    finish(result)
   }
  }
 }

 val importLauncher=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri->
  if(uri!=null){pendingUri=uri;dialogPassword="";passwordAction=PasswordAction.RESTORE}
 }

 Card(modifier.fillMaxWidth()){
  Column(Modifier.padding(horizontal=14.dp,vertical=4.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
   Row(verticalAlignment=Alignment.CenterVertically){
    Text("ब्याकअप र डाटा",style=MaterialTheme.typography.titleMedium,modifier=Modifier.weight(1f))
    TextButton(onClick={expanded=!expanded}){Text(if(expanded)"लुकाउनुहोस्" else "देखाउनुहोस्")}
   }
   if(expanded){
    Text("पासवर्डले सुरक्षित ब्याकअप फाइल निर्यात वा पुनर्स्थापना गर्नुहोस्। पासवर्ड बिर्सिए ब्याकअप फिर्ता पाइँदैन।",style=MaterialTheme.typography.bodySmall)
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
     OutlinedButton(enabled=!busy,onClick={dialogPassword="";passwordAction=PasswordAction.EXPORT},modifier=Modifier.weight(1f)){Text("ब्याकअप निर्यात")}
     OutlinedButton(enabled=!busy,onClick={importLauncher.launch(arrayOf("*/*"))},modifier=Modifier.weight(1f)){Text("पुनर्स्थापना")}
    }
    TextButton(enabled=!busy,onClick={confirmDelete=true},colors=ButtonDefaults.textButtonColors(contentColor=MaterialTheme.colorScheme.error)){Text("सबै डाटा मेट्नुहोस्")}
    Spacer(Modifier.height(8.dp))
   }
   if(busy) LinearProgressIndicator(Modifier.fillMaxWidth())
  }
 }

 passwordAction?.let{action->
  AlertDialog(
   onDismissRequest={passwordAction=null;dialogPassword=""},
   title={Text(if(action==PasswordAction.EXPORT)"ब्याकअप पासवर्ड" else "पुनर्स्थापना पासवर्ड")},
   text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
    OutlinedTextField(value=dialogPassword,onValueChange={dialogPassword=it},label={Text("पासवर्ड (कम्तीमा १० अक्षर)")},visualTransformation=PasswordVisualTransformation(),singleLine=true)
    if(action==PasswordAction.RESTORE) Text("पुनर्स्थापना गर्दा हालको सबै डाटा ब्याकअपले प्रतिस्थापन हुनेछ।",style=MaterialTheme.typography.bodySmall)
   }},
   confirmButton={TextButton(enabled=dialogPassword.length>=10,onClick={
    val pass=dialogPassword
    dialogPassword=""
    when(action){
     PasswordAction.EXPORT->{pendingPassword=pass;passwordAction=null;exportLauncher.launch(BackupManager.suggestedName())}
     PasswordAction.RESTORE->{
      val uri=pendingUri
      pendingUri=null;passwordAction=null
      if(uri!=null){
       busy=true
       scope.launch{
        val result=runCatching{BackupManager.restore(context,db,uri,pass.toCharArray())}
        result.onSuccess{message="ब्याकअप पुनर्स्थापित भयो (${it.parties.size} पार्टी, ${it.entries.size} कारोबार)"}
        finish(result)
       }
      }
     }
    }
   }){Text(if(action==PasswordAction.EXPORT)"निर्यात गर्नुहोस्" else "पुनर्स्थापना गर्नुहोस्")}},
   dismissButton={TextButton(onClick={passwordAction=null;dialogPassword=""}){Text("रद्द गर्नुहोस्")}}
  )
 }

 if(confirmDelete){
  AlertDialog(
   onDismissRequest={confirmDelete=false},
   title={Text("सबै डाटा मेट्ने?")},
   text={Text("सबै पार्टी र कारोबार स्थायी रूपमा मेटिनेछ। यो फिर्ता गर्न सकिँदैन।")},
   confirmButton={TextButton(onClick={
    confirmDelete=false;busy=true
    scope.launch{
     val result=runCatching{BackupManager.deleteAll(db)}
     result.onSuccess{message="सबै डाटा मेटियो"}
     finish(result)
    }
   }){Text("मेट्नुहोस्")}},
   dismissButton={TextButton(onClick={confirmDelete=false}){Text("रद्द गर्नुहोस्")}}
  )
 }

 message?.let{
  AlertDialog(
   onDismissRequest={message=null},
   title={Text("सूचना")},
   text={Text(it)},
   confirmButton={TextButton(onClick={message=null}){Text("ठीक छ")}}
  )
 }
}
