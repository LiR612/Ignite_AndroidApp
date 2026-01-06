package com.igniteapp.ignite.screens.organisation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.igniteapp.ignite.ui.components.RegistrationScaffold
import com.igniteapp.ignite.viewmodel.organisation.OrganisationRegistViewModel

@Composable
fun OrganisationRegistRepDetailsScreen(
    viewModel: OrganisationRegistViewModel,
    onNextClick: () -> Unit,
    onLoginClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val name by viewModel.representativeName.collectAsState()
    val email by viewModel.representativeEmail.collectAsState()
    val phone by viewModel.representativePhone.collectAsState()
    val password by viewModel.password.collectAsState()
    val confirmPassword by viewModel.confirmPassword.collectAsState()
    val isFormValid by viewModel.isFormValid.collectAsState()

    val nameError by viewModel.nameError.collectAsState()
    val emailError by viewModel.emailError.collectAsState()
    val phoneError by viewModel.phoneError.collectAsState()
    val passwordError by viewModel.passwordError.collectAsState()
    val confirmPasswordError by viewModel.confirmPasswordError.collectAsState()

    val nameTouched by viewModel.nameTouched.collectAsState()
    val emailTouched by viewModel.emailTouched.collectAsState()
    val phoneTouched by viewModel.phoneTouched.collectAsState()
    val passwordTouched by viewModel.passwordTouched.collectAsState()
    val confirmPasswordTouched by viewModel.confirmPasswordTouched.collectAsState()

    RegistrationScaffold(
        currentStep = 0,
        totalSteps = 5,
        titleText = "Organisation Registration",
        subtitleText = "Your Details",
        onBackClick = onBackClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
//            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "Input your details as a representative for your organisation",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
            )
            OutlinedTextField(
                value = name,
                onValueChange = viewModel::updateRepresentativeName,
                label = { Text("Full Name") },
                isError = nameTouched && nameError != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (nameTouched && nameError != null) {
                Text(nameError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            OutlinedTextField(
                value = phone,
                onValueChange = viewModel::updateRepresentativePhone,
                label = { Text("Phone Number") },
                isError = phoneTouched && phoneError != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (phoneTouched && phoneError != null) {
                Text(phoneError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            OutlinedTextField(
                value = email,
                onValueChange = viewModel::updateRepresentativeEmail,
                label = { Text("Email") },
                isError = emailTouched && emailError != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (emailTouched && emailError != null) {
                Text(emailError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            OutlinedTextField(
                value = password,
                onValueChange = viewModel::updatePassword,
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                isError = passwordTouched && passwordError != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (passwordTouched && passwordError != null) {
                Text(passwordError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = viewModel::updateConfirmPassword,
                label = { Text("Confirm Password") },
                visualTransformation = PasswordVisualTransformation(),
                isError = confirmPasswordTouched && confirmPasswordError != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (confirmPasswordTouched && confirmPasswordError != null) {
                Text(confirmPasswordError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = onNextClick,
                enabled = isFormValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Next")
            }

            Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Already have an account? ",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                TextButton(
                    onClick = onLoginClick,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Log in",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}