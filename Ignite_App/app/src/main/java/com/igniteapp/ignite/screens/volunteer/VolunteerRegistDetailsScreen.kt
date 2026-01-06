package com.igniteapp.ignite.screens.volunteer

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
import androidx.compose.ui.unit.dp
import com.igniteapp.ignite.ui.components.RegistrationScaffold
import com.igniteapp.ignite.viewmodel.volunteer.VolunteerRegistViewModel

@Composable
fun VolunteerRegistDetailsScreen(
    viewModel: VolunteerRegistViewModel,
    onNext: () -> Unit,
    onLoginClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val name by viewModel.name.collectAsState()
    val email by viewModel.email.collectAsState()
    val phone by viewModel.phone.collectAsState()
    val password by viewModel.password.collectAsState()
    val confirmPassword by viewModel.confirmPassword.collectAsState()
    val isOver18 by viewModel.isOver18.collectAsState()
    val isFormValid by viewModel.isFormValid.collectAsState()

    val nameError by viewModel.nameError.collectAsState()
    val emailError by viewModel.emailError.collectAsState()
    val phoneError by viewModel.phoneError.collectAsState()
    val passwordError by viewModel.passwordError.collectAsState()
    val confirmPasswordError by viewModel.confirmPasswordError.collectAsState()
    val ageError by viewModel.ageError.collectAsState()

    val nameTouched by viewModel.nameTouched.collectAsState()
    val emailTouched by viewModel.emailTouched.collectAsState()
    val phoneTouched by viewModel.phoneTouched.collectAsState()
    val passwordTouched by viewModel.passwordTouched.collectAsState()
    val confirmPasswordTouched by viewModel.confirmPasswordTouched.collectAsState()
    val ageTouched by viewModel.ageTouched.collectAsState()

    RegistrationScaffold(
        currentStep = 0,
        totalSteps = 7,
        titleText = "Volunteer Registration",
        subtitleText = "Your Details",
        onBackClick = onBackClick
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = viewModel::updateName,
                label = { Text("Full Name") },
                isError = nameTouched && nameError != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (nameTouched && nameError != null) {
                Text(nameError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            OutlinedTextField(
                value = phone,
                onValueChange = viewModel::updatePhone,
                label = { Text("Phone Number") },
                isError = phoneTouched && phoneError != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (phoneTouched && phoneError != null) {
                Text(phoneError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            OutlinedTextField(
                value = email,
                onValueChange = viewModel::updateEmail,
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = isOver18,
                        onValueChange = viewModel::updateIsOver18
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isOver18,
                    onCheckedChange = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "I confirm I am 18 years or older",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
            }
            if (ageTouched && ageError != null) {
                Text(ageError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = onNext,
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