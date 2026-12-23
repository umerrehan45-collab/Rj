package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CompanyTag
import com.example.data.DEFAULT_COMPANY_ID
import com.example.data.ParsedBackupBundle
import com.example.data.STATUS_ACTIVE
import com.example.data.StaffRole
import com.example.data.VyaparCompany
import com.example.data.VyaparDataTools
import com.example.data.VyaparFormatters
import com.example.data.VyaparItem
import com.example.ui.theme.ReceiveGreen
import com.example.ui.theme.ReceiveGreenContainer

data class BusinessProfileInput(
    val ownerName: String = "",
    val firmPrefix: String = "",
    val bankName: String = "",
    val bankAccountNumber: String = "",
    val ifscCode: String = "",
    val upiId: String = ""
)

@Composable
fun ManageCompaniesScreen(
    state: VyaparUiState.Success,
    isSaving: Boolean,
    onSwitchCompany: (VyaparCompany) -> Unit,
    onSaveCompany: (String?, String, String, String, String, String, CompanyTag, BusinessProfileInput, () -> Unit) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var showBusinessProfileDialog by remember { mutableStateOf(false) }
    var editingCompanyId by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var gstin by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf(CompanyTag.REGULAR) }
    var ownerName by remember { mutableStateOf("") }
    var firmPrefix by remember { mutableStateOf("") }
    var bankName by remember { mutableStateOf("") }
    var bankAccountNumber by remember { mutableStateOf("") }
    var ifscCode by remember { mutableStateOf("") }
    var upiId by remember { mutableStateOf("") }

    fun loadBusinessProfileDefaults() {
        ownerName = state.settings.ownerName
        firmPrefix = state.extra.firmPrefix
        bankName = state.settings.bankName
        bankAccountNumber = state.settings.bankAccountNumber
        ifscCode = state.settings.ifscCode
        upiId = state.settings.upiId
    }

    val companies = remember(state.allCompanies, state.settings.businessName) {
        if (state.allCompanies.isEmpty()) {
            listOf(
                VyaparCompany(
                    id = DEFAULT_COMPANY_ID,
                    userId = state.settings.userId,
                    name = state.settings.businessName.ifBlank { "My Company" },
                    phone = state.settings.phone,
                    gstin = state.settings.gstin,
                    address = state.settings.address,
                    companyTag = CompanyTag.REGULAR.name
                )
            )
        } else state.allCompanies
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(state.strings.companies, style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Separate books per firm (e.g. My Company & ESTIMATED BILL)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        editingCompanyId = null
                        name = ""
                        phone = ""
                        email = ""
                        gstin = ""
                        address = ""
                        tag = CompanyTag.REGULAR
                        loadBusinessProfileDefaults()
                        showCreateDialog = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Firm")
                }
            }
        }

        items(companies, key = { it.id }) { company ->
            val isActive = company.id == state.activeCompanyId
            Card(
                onClick = { onSwitchCompany(company) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isActive) ReceiveGreenContainer else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, if (isActive) ReceiveGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Rounded.Business,
                                contentDescription = null,
                                tint = if (isActive) ReceiveGreen else MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    company.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(company.resolvedTag().label, style = MaterialTheme.typography.bodySmall)
                                if (company.phone.isNotBlank()) {
                                    Text("Ph: ${company.phone}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        TextButton(
                            onClick = {
                                editingCompanyId = company.id
                                name = company.name
                                phone = company.phone
                                email = company.email.ifBlank {
                                    if (company.id == state.activeCompanyId) state.settings.email else ""
                                }
                                gstin = company.gstin
                                address = company.address
                                tag = company.resolvedTag()
                                loadBusinessProfileDefaults()
                                showCreateDialog = true
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("edit_company_${company.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit ${company.name}",
                                tint = if (isActive) ReceiveGreen else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Edit",
                                fontWeight = FontWeight.SemiBold,
                                color = if (isActive) ReceiveGreen else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isActive) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Active", tint = ReceiveGreen, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Active", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = ReceiveGreen)
                        } else {
                            OutlinedButton(
                                onClick = { onSwitchCompany(company) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Switch")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        val isEditing = editingCompanyId != null
        AlertDialog(
            onDismissRequest = {
                showCreateDialog = false
                editingCompanyId = null
            },
            title = { Text(if (isEditing) "Edit Company / Shop" else "Add New Company / Shop") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompanyTag.entries.forEach { t ->
                            FilterChip(
                                selected = tag == t,
                                onClick = {
                                    tag = t
                                    if (t == CompanyTag.ESTIMATED_BILL && name.isBlank()) name = "ESTIMATED BILL"
                                },
                                label = { Text(t.label) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    // Prominent Business Profile item right inside Edit Company / Shop list
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, Color(0xFF90CAF9)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showBusinessProfileDialog = true }
                            .testTag("business_profile_row")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = "Business Profile",
                                tint = Color(0xFF1565C0),
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Business Profile",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF111827)
                                )
                                Text(
                                    text = if (ownerName.isNotBlank()) "Owner: $ownerName" else "Owner, Bank, IFSC/IBAN & Raast",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF4B5563),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Open Business Profile",
                                tint = Color(0xFF1565C0),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(80) },
                        label = { Text("Company Name *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("company_name_input")
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.take(24) },
                        label = { Text("Phone") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it.take(80) },
                        label = { Text("Email") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("company_email_input")
                    )
                    OutlinedTextField(
                        value = gstin,
                        onValueChange = { gstin = it.take(24) },
                        label = { Text("GSTIN / TIN") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it.take(200) },
                        label = { Text("Address") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            val profile = BusinessProfileInput(
                                ownerName = ownerName,
                                firmPrefix = firmPrefix,
                                bankName = bankName,
                                bankAccountNumber = bankAccountNumber,
                                ifscCode = ifscCode,
                                upiId = upiId
                            )
                            onSaveCompany(editingCompanyId, name, phone, email, gstin, address, tag, profile) {
                                name = ""; phone = ""; email = ""; gstin = ""; address = ""
                                editingCompanyId = null
                                showCreateDialog = false
                            }
                        }
                    },
                    enabled = !isSaving,
                    modifier = Modifier.testTag("save_company_button")
                ) { Text(if (isEditing) "Save Changes" else "Create & Switch") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCreateDialog = false
                        editingCompanyId = null
                    }
                ) { Text("Cancel") }
            }
        )
    }

    if (showBusinessProfileDialog) {
        BusinessProfileDialog(
            businessName = name,
            phone = phone,
            email = email,
            gstin = gstin,
            address = address,
            ownerName = ownerName,
            firmPrefix = firmPrefix,
            bankName = bankName,
            bankAccountNumber = bankAccountNumber,
            ifscCode = ifscCode,
            upiId = upiId,
            isSaving = isSaving,
            onDismiss = { showBusinessProfileDialog = false },
            onSave = { n, ph, em, gs, addr, profile ->
                name = n
                phone = ph
                email = em
                gstin = gs
                address = addr
                ownerName = profile.ownerName
                firmPrefix = profile.firmPrefix
                bankName = profile.bankName
                bankAccountNumber = profile.bankAccountNumber
                ifscCode = profile.ifscCode
                upiId = profile.upiId
                if (editingCompanyId != null && n.isNotBlank()) {
                    onSaveCompany(editingCompanyId, n, ph, em, gs, addr, tag, profile) {
                        showBusinessProfileDialog = false
                    }
                } else {
                    showBusinessProfileDialog = false
                }
            }
        )
    }
}

@Composable
private fun BusinessProfileDialog(
    businessName: String,
    phone: String,
    email: String,
    gstin: String,
    address: String,
    ownerName: String,
    firmPrefix: String,
    bankName: String,
    bankAccountNumber: String,
    ifscCode: String,
    upiId: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, BusinessProfileInput) -> Unit
) {
    var localName by remember(businessName) { mutableStateOf(businessName) }
    var localPhone by remember(phone) { mutableStateOf(phone) }
    var localEmail by remember(email) { mutableStateOf(email) }
    var localGstin by remember(gstin) { mutableStateOf(gstin) }
    var localAddress by remember(address) { mutableStateOf(address) }
    var localOwner by remember(ownerName) { mutableStateOf(ownerName) }
    var localPrefix by remember(firmPrefix) { mutableStateOf(firmPrefix) }
    var localBank by remember(bankName) { mutableStateOf(bankName) }
    var localAcc by remember(bankAccountNumber) { mutableStateOf(bankAccountNumber) }
    var localIfsc by remember(ifscCode) { mutableStateOf(ifscCode) }
    var localUpi by remember(upiId) { mutableStateOf(upiId) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        BackHandler(onBack = onDismiss)
        Surface(color = Color(0xFFF1F5F9), modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(color = Color(0xFF1565C0), shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .heightIn(min = 58.dp)
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Text(
                            text = "Business Profile",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White,
                            modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Business Identity",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1565C0)
                            )
                            OutlinedTextField(
                                value = localName,
                                onValueChange = { localName = it.take(80) },
                                label = { Text("Business / Shop Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("profile_business_name_input")
                            )
                            OutlinedTextField(
                                value = localOwner,
                                onValueChange = { localOwner = it.take(80) },
                                label = { Text("Owner Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("business_owner_input")
                            )
                            OutlinedTextField(
                                value = localPhone,
                                onValueChange = { localPhone = it.take(24) },
                                label = { Text("Phone Number") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = localEmail,
                                onValueChange = { localEmail = it.take(80) },
                                label = { Text("Email") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = localGstin,
                                onValueChange = { localGstin = it.take(24) },
                                label = { Text("GSTIN / TIN") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = localAddress,
                                onValueChange = { localAddress = it.take(200) },
                                label = { Text("Business Address") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = localPrefix,
                                onValueChange = { localPrefix = it.take(40) },
                                label = { Text("Firm Prefix") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("business_firm_prefix_input")
                            )
                        }
                    }

                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Bank & Payment Details",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1565C0)
                            )
                            OutlinedTextField(
                                value = localBank,
                                onValueChange = { localBank = it.take(60) },
                                label = { Text("Bank Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("business_bank_name_input")
                            )
                            OutlinedTextField(
                                value = localAcc,
                                onValueChange = { localAcc = it.take(40) },
                                label = { Text("Account Number") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("business_bank_account_input")
                            )
                            OutlinedTextField(
                                value = localIfsc,
                                onValueChange = { localIfsc = it.take(20) },
                                label = { Text("IFSC / IBAN Code") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("business_ifsc_input")
                            )
                            OutlinedTextField(
                                value = localUpi,
                                onValueChange = { localUpi = it.take(80) },
                                label = { Text("UPI / Raast / JazzCash ID") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("business_upi_input")
                            )
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFFCBD5E1))
                Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Button(
                            onClick = {
                                onSave(
                                    localName,
                                    localPhone,
                                    localEmail,
                                    localGstin,
                                    localAddress,
                                    BusinessProfileInput(
                                        ownerName = localOwner,
                                        firmPrefix = localPrefix,
                                        bankName = localBank,
                                        bankAccountNumber = localAcc,
                                        ifscCode = localIfsc,
                                        upiId = localUpi
                                    )
                                )
                            },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("save_business_profile_button")
                        ) {
                            Text("Save Business Profile", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FixedAssetsScreen(
    state: VyaparUiState.Success,
    isSaving: Boolean,
    onSaveAsset: (String?, String, String, String, Double, Double, String, () -> Unit) -> Unit,
    onDeleteAsset: (String) -> Unit
) {
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    var showAdd by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Furniture") }
    var valueText by remember { mutableStateOf("") }
    var depText by remember { mutableStateOf("10") }
    var notes by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(state.strings.fixedAssets, style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Total Value: ${VyaparFormatters.formatAmount(state.totalFixedAssetValue, sym, dec)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Button(onClick = { showAdd = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Asset")
                }
            }
        }

        if (state.fixedAssets.isEmpty()) {
            item {
                EmptySectionCard(
                    icon = Icons.Rounded.Business,
                    title = "No Fixed Assets recorded",
                    subtitle = "Track furniture, machinery, computers, refrigerators, and vehicles here.",
                    actionLabel = "Add Fixed Asset",
                    onActionClick = { showAdd = true }
                )
            }
        } else {
            items(state.fixedAssets, key = { it.id }) { asset ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(asset.name, style = MaterialTheme.typography.titleMedium)
                            Text("${asset.category} • Bought: ${asset.purchaseDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "Current Value: ${VyaparFormatters.formatAmount(asset.currentValue(), sym, dec)} (${asset.depreciationPercent.toInt()}% dep)",
                                style = MaterialTheme.typography.labelMedium,
                                color = ReceiveGreen
                            )
                        }
                        IconButton(onClick = { onDeleteAsset(asset.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove Asset")
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Fixed Asset") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it.take(80) }, label = { Text("Asset Name (e.g. Counter, Fridge)") }, singleLine = true)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Furniture", "Machinery", "Electronics", "Vehicle").forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) }, modifier = Modifier.heightIn(min = 48.dp))
                        }
                    }
                    OutlinedTextField(
                        value = valueText,
                        onValueChange = { valueText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Purchase Value ($sym)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = depText,
                        onValueChange = { depText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Depreciation %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(value = notes, onValueChange = { notes = it.take(200) }, label = { Text("Notes") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val v = valueText.toDoubleOrNull() ?: 0.0
                        if (name.isNotBlank() && v > 0) {
                            onSaveAsset(null, name, category, VyaparFormatters.todayDateKey(), v, depText.toDoubleOrNull() ?: 0.0, notes) {
                                name = ""; valueText = ""; notes = ""; showAdd = false
                            }
                        }
                    },
                    enabled = !isSaving
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun StockTransferScreen(
    state: VyaparUiState.Success,
    isSaving: Boolean,
    onTransfer: (VyaparCompany, VyaparItem, Double, String, () -> Unit) -> Unit
) {
    val otherStores = remember(state.allCompanies, state.activeCompanyId) {
        state.allCompanies.filter { it.id != state.activeCompanyId }
    }
    var selectedTarget by remember(otherStores) { mutableStateOf(otherStores.firstOrNull()) }
    var selectedItem by remember(state.items) { mutableStateOf(state.items.firstOrNull()) }
    var qtyText by remember { mutableStateOf("1") }
    var notes by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(state.strings.stockTransfer, style = MaterialTheme.typography.titleLarge)
            Text(
                "Move item quantities from ${state.effectiveBusinessName} to another store/company.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (otherStores.isEmpty() || state.items.isEmpty()) {
            item {
                EmptySectionCard(
                    icon = Icons.Rounded.SwapHoriz,
                    title = if (otherStores.isEmpty()) "Add a 2nd store/company first" else "No items to transfer",
                    subtitle = "Go to Manage Companies in the side menu to add another branch/store, and ensure items exist in stock."
                )
            }
        } else {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Target Store", style = MaterialTheme.typography.labelLarge)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            otherStores.forEach { store ->
                                FilterChip(
                                    selected = selectedTarget?.id == store.id,
                                    onClick = { selectedTarget = store },
                                    label = { Text(store.name) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }

                        Text("Select Item", style = MaterialTheme.typography.labelLarge)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.items.forEach { item ->
                                FilterChip(
                                    selected = selectedItem?.id == item.id,
                                    onClick = { selectedItem = item },
                                    label = { Text("${item.name} (${VyaparFormatters.formatQty(item.stockQty)})") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = qtyText,
                            onValueChange = { qtyText = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Transfer Quantity") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it.take(200) },
                            label = { Text("Remarks / Transfer Note") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val tgt = selectedTarget
                                val itm = selectedItem
                                val q = qtyText.toDoubleOrNull() ?: 0.0
                                if (tgt != null && itm != null && q > 0.0) {
                                    onTransfer(tgt, itm, q, notes) { qtyText = "1"; notes = "" }
                                }
                            },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (isSaving) "Transferring..." else "Transfer Stock Now")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OnlineStoreScreen(
    state: VyaparUiState.Success,
    onToggleOnlineStore: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    val catalogText = remember(state.items, state.effectiveBusinessName, state.settings) {
        buildString {
            appendLine("*${state.effectiveBusinessName} - Online Dukaan Catalog*")
            appendLine(state.extra.onlineStoreTagline)
            if (state.settings.phone.isNotBlank()) appendLine("Order WhatsApp: ${state.settings.phone}")
            appendLine("-------------------------")
            state.items.forEachIndexed { idx, item ->
                appendLine("${idx + 1}. *${item.name}* — ${VyaparFormatters.formatAmount(item.salePrice, sym, dec)} / ${item.unit}")
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(state.strings.onlineStore, style = MaterialTheme.typography.titleLarge)
                        }
                        Switch(checked = state.extra.onlineStoreEnabled, onCheckedChange = onToggleOnlineStore)
                    }
                    Text(
                        "Share your live product catalog with customers on WhatsApp to take instant orders.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        onClick = {
                            shareOnWhatsApp(context, "${state.effectiveBusinessName} Catalog", catalogText)
                        },
                        enabled = state.items.isNotEmpty() && state.extra.onlineStoreEnabled,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Share Store Catalog on WhatsApp")
                    }
                }
            }
        }

        items(state.items, key = { it.id }) { item ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            if (item.description.isNotBlank()) item.description else "In Stock: ${VyaparFormatters.formatQty(item.stockQty)} ${item.unit}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        VyaparFormatters.formatAmount(item.salePrice, sym, dec),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ReceiveGreen
                    )
                }
            }
        }
    }
}

@Composable
fun SyncAndDesktopScreen(
    state: VyaparUiState.Success,
    onToggleEnhancedSync: (Boolean) -> Unit
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = ReceiveGreen)
                        Spacer(Modifier.width(8.dp))
                        Text("Sync & Share (Multi-Device)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "Your RJ Mera Vyapar account syncs automatically across multiple mobile devices signed in with the same Google account.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Enhanced Real-Time Sync", style = MaterialTheme.typography.titleSmall)
                        Switch(checked = state.extra.enhancedSyncEnabled, onCheckedChange = onToggleEnhancedSync)
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Computer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Get Desktop Billing Software", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "Use the same Google account or export your Backup / CSV files to continue billing on your PC/Desktop seamlessly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            val json = VyaparDataTools.exportBackupJson(
                                state.allCompanies, state.parties, state.items, state.transactions, state.fixedAssets, state.settings
                            )
                            sharePlainText(context, "${state.effectiveBusinessName} Desktop Sync Data", json)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("Export Sync Snapshot for Desktop")
                    }
                }
            }
        }
    }
}

@Composable
fun BackupRestoreScreen(
    state: VyaparUiState.Success,
    isSaving: Boolean,
    onBackupNow: () -> Unit,
    onRestoreJson: (String, () -> Unit) -> Unit,
    onRestoreParsedBackup: (ParsedBackupBundle, () -> Unit) -> Unit,
    onShowMessage: (String) -> Unit,
    onUpdateAutoBackup: (Boolean, String) -> Unit
) {
    val context = LocalContext.current
    var showRestoreDialog by remember { mutableStateOf(false) }
    var restoreJsonText by remember { mutableStateOf("") }
    var pendingPreviewBundle by remember { mutableStateOf<ParsedBackupBundle?>(null) }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val parsed = VyaparDataTools.parseBackupFromUri(context, uri)
                if (parsed.totalCount == 0) {
                    onShowMessage("No parties, items, or transactions found in selected backup.")
                } else {
                    pendingPreviewBundle = parsed
                }
            } catch (e: Exception) {
                onShowMessage(e.localizedMessage ?: "Failed to read backup file.")
            }
        }
    }

    val saveJsonBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        if (uri != null) {
            try {
                val json = VyaparDataTools.exportBackupJson(
                    state.allCompanies, state.parties, state.items, state.transactions, state.fixedAssets, state.settings
                )
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                onBackupNow()
                onShowMessage("Backup file saved to device")
            } catch (e: Exception) {
                onShowMessage(e.localizedMessage ?: "Could not save backup file.")
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(state.strings.backupRestore, style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        "Last Backup: ${state.extra.lastBackupText}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ReceiveGreen
                    )
                    Text(
                        "Supports real Vyapar (.vyb / .vyp / ZIP SQLite) and RJ Mera Vyapar (.vyb) backups.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = {
                            onBackupNow()
                            val json = VyaparDataTools.exportBackupJson(
                                state.allCompanies, state.parties, state.items, state.transactions, state.fixedAssets, state.settings
                            )
                            sharePlainText(context, "RJ Mera Vyapar Backup (${VyaparFormatters.todayDateKey()})", json)
                        },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Backup Now (Cloud + Share)", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            saveJsonBackupLauncher.launch("RJ_Mera_Vyapar_${VyaparFormatters.todayDateKey()}.vyb")
                        },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save Backup File to Phone (.vyb)")
                    }

                    Button(
                        onClick = { openBackupLauncher.launch(arrayOf("*/*")) },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                    ) {
                        Icon(Icons.Rounded.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Restore Vyapar (.vyb / .vyp) / JSON File", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { showRestoreDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("Paste Backup JSON Manually")
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Backup Settings", style = MaterialTheme.typography.titleMedium)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Auto Backup", style = MaterialTheme.typography.titleSmall)
                            Text("Automatically sync daily backups to cloud", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = state.extra.autoBackupEnabled,
                            onCheckedChange = { onUpdateAutoBackup(it, state.extra.backupFrequency) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("DAILY", "WEEKLY").forEach { freq ->
                            FilterChip(
                                selected = state.extra.backupFrequency == freq,
                                onClick = { onUpdateAutoBackup(state.extra.autoBackupEnabled, freq) },
                                label = { Text(freq) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    pendingPreviewBundle?.let { bundle ->
        AlertDialog(
            onDismissRequest = { pendingPreviewBundle = null },
            title = { Text("Import ${bundle.sourceFormat}?") },
            text = {
                Text(
                    "Found ${bundle.parties.size} parties, ${bundle.items.size} items, and ${bundle.transactions.size} transactions. Restore them into '${state.effectiveBusinessName}'?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRestoreParsedBackup(bundle) { pendingPreviewBundle = null }
                    },
                    enabled = !isSaving
                ) { Text("Restore (${bundle.totalCount})") }
            },
            dismissButton = {
                TextButton(onClick = { pendingPreviewBundle = null }) { Text("Cancel") }
            }
        )
    }

    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            title = { Text("Restore Backup") },
            text = {
                OutlinedTextField(
                    value = restoreJsonText,
                    onValueChange = { restoreJsonText = it },
                    label = { Text("Paste Backup JSON here") },
                    minLines = 4,
                    maxLines = 8
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (restoreJsonText.isNotBlank()) {
                            onRestoreJson(restoreJsonText) { restoreJsonText = ""; showRestoreDialog = false }
                        }
                    },
                    enabled = !isSaving
                ) { Text("Restore Now") }
            },
            dismissButton = { TextButton(onClick = { showRestoreDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun UserManagementScreen(
    state: VyaparUiState.Success,
    isSaving: Boolean,
    onSaveMember: (String?, String, StaffRole, Boolean, Boolean, Boolean, Boolean, String, () -> Unit) -> Unit,
    onDeleteMember: (String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    var memberName by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(StaffRole.BILLING_OPERATOR) }
    var canReports by remember { mutableStateOf(false) }
    var canEdit by remember { mutableStateOf(true) }
    var canDelete by remember { mutableStateOf(false) }
    var canSettings by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(state.strings.userManagement, style = MaterialTheme.typography.titleLarge)
                Button(onClick = { showAdd = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Staff")
                }
            }
        }

        if (state.userRoles.isEmpty()) {
            item {
                EmptySectionCard(
                    icon = Icons.Rounded.VerifiedUser,
                    title = "No staff permissions added",
                    subtitle = "Add managers or billing operators and control who can view reports, edit bills, or delete records.",
                    actionLabel = "Add Staff Member",
                    onActionClick = { showAdd = true }
                )
            }
        } else {
            items(state.userRoles, key = { it.id }) { m ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(m.memberName, style = MaterialTheme.typography.titleMedium)
                            Text(m.resolvedRole().label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            val perms = buildList {
                                if (m.canViewReports) add("Reports")
                                if (m.canEditTransactions) add("Edit")
                                if (m.canDeleteTransactions) add("Delete")
                                if (m.canManageSettings) add("Settings")
                            }.joinToString(" • ").ifBlank { "View Only" }
                            Text(perms, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDeleteMember(m.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove staff")
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Old User Activity (${state.activityLogs.size})", style = MaterialTheme.typography.titleMedium)
            }
        }

        items(state.activityLogs.take(30), key = { it.id }) { log ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(log.actionTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("${log.dateKey} ${log.timeText}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("${log.actorName} • ${log.details}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Staff Permissions") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = memberName, onValueChange = { memberName = it.take(80) }, label = { Text("Staff Name *") }, singleLine = true)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StaffRole.entries.forEach { r ->
                            FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.label) }, modifier = Modifier.heightIn(min = 48.dp))
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Can View Reports")
                        Switch(checked = canReports, onCheckedChange = { canReports = it })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Can Edit Bills")
                        Switch(checked = canEdit, onCheckedChange = { canEdit = it })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Can Delete Entries")
                        Switch(checked = canDelete, onCheckedChange = { canDelete = it })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Can Manage Settings")
                        Switch(checked = canSettings, onCheckedChange = { canSettings = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (memberName.isNotBlank()) {
                            onSaveMember(null, memberName, role, canReports, canEdit, canDelete, canSettings, STATUS_ACTIVE) {
                                memberName = ""; showAdd = false
                            }
                        }
                    },
                    enabled = !isSaving
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}
