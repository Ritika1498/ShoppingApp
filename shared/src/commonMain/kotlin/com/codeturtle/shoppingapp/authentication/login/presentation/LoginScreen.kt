package com.codeturtle.shoppingapp.authentication.login.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

private val LoginBackground = Color(0xFF303030)
private val LoginFieldColor = Color(0xFF20B9B8)
private val LoginAccent = Color(0xFFFFC400)

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = koinViewModel()
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()
    val loginResponse = viewModel.loginResponse.value
    val responseEvent = viewModel.responseEvent.collectAsState(initial = null)
    val scope = rememberCoroutineScope()
    var token: String = ""


    responseEvent.value.let { it ->
        when(it){
            is ResponseEvent.Login -> {
                if (loginResponse.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = LoginBackground,
                        strokeWidth = 2.dp
                    )        }
                else if (loginResponse.errorMessage.isNotBlank()) {
                    Text(text = "Invalid credentials", Modifier.size(20.dp))
                }
                else if (loginResponse.isSuccess) {
                    LaunchedEffect(Unit) {
                        scope.launch {
                            onLoginSuccess()
                        }
                    }
                    Text(text = "Login Successful",
                        Modifier.size(20.dp), color = Color.White
                    )

                }
            }
            else->
            {
                Text(text = "Api failed", Modifier.size(20.dp))
            }
        }

        }

    LoginContent(
        state = uiState.value,
        onEvent = viewModel::onEvent
    )
}

@Composable
fun LoginContent(
    state: LoginUiState,
    onEvent: (LoginEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = LoginBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Shopping",
                color = Color.White,
                fontSize = 20.sp,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(30.dp))
            ShoppingCartArtwork()
            Spacer(modifier = Modifier.height(28.dp))

            LoginInput(
                value = state.username,
                onValueChange = { onEvent(LoginEvent.UsernameChanged(it)) },
                placeholder = "Username",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                leadingIcon = { UserIcon() }
            )
            Spacer(modifier = Modifier.height(16.dp))
            LoginInput(
                value = state.password,
                onValueChange = { onEvent(LoginEvent.PasswordChanged(it)) },
                placeholder = "Password",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                leadingIcon = { LockIcon() }
            )

            Spacer(modifier = Modifier.height(48.dp))
            Button(
                onClick = {
                    onEvent(LoginEvent.SubmitLogin)
                    },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LoginAccent,
                    contentColor = LoginBackground,
                    disabledContainerColor = LoginAccent.copy(alpha = 0.55f),
                    disabledContentColor = LoginBackground.copy(alpha = 0.7f)
                )
            ) {
                Text(
                    text = "Sign in",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun LoginInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardOptions: KeyboardOptions,
    leadingIcon: @Composable () -> Unit,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(50))
            .background(LoginFieldColor)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        leadingIcon()
        Spacer(modifier = Modifier.width(14.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                keyboardOptions = keyboardOptions,
                visualTransformation = visualTransformation,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(Color.White),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ShoppingCartArtwork() {
    Canvas(modifier = Modifier.size(width = 150.dp, height = 100.dp)) {
        val strokeWidth = 3.dp.toPx()
        val cart = Path().apply {
            moveTo(size.width * 0.08f, size.height * 0.08f)
            lineTo(size.width * 0.18f, size.height * 0.08f)
            lineTo(size.width * 0.34f, size.height * 0.76f)
            lineTo(size.width * 0.76f, size.height * 0.76f)
        }
        drawPath(
            path = cart,
            color = LoginAccent,
            style = Stroke(width = strokeWidth)
        )

        val basket = Path().apply {
            moveTo(size.width * 0.25f, size.height * 0.22f)
            lineTo(size.width * 0.90f, size.height * 0.22f)
            lineTo(size.width * 0.77f, size.height * 0.58f)
            lineTo(size.width * 0.34f, size.height * 0.58f)
            close()
        }
        drawPath(
            path = basket,
            color = LoginAccent,
            style = Stroke(width = strokeWidth)
        )
        drawCircle(
            color = LoginAccent,
            radius = size.width * 0.045f,
            center = androidx.compose.ui.geometry.Offset(size.width * 0.43f, size.height * 0.90f),
            style = Stroke(width = strokeWidth)
        )
        drawCircle(
            color = LoginAccent,
            radius = size.width * 0.045f,
            center = androidx.compose.ui.geometry.Offset(size.width * 0.74f, size.height * 0.90f),
            style = Stroke(width = strokeWidth)
        )
    }
}

@Composable
private fun UserIcon() {
    Canvas(modifier = Modifier.size(20.dp)) {
        val strokeWidth = 1.5.dp.toPx()
        drawCircle(
            color = Color.White,
            radius = size.width * 0.19f,
            center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height * 0.28f),
            style = Stroke(width = strokeWidth)
        )
        val shoulders = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.88f)
            lineTo(size.width * 0.18f, size.height * 0.72f)
            quadraticTo(
                size.width / 2f,
                size.height * 0.43f,
                size.width * 0.82f,
                size.height * 0.72f
            )
            lineTo(size.width * 0.82f, size.height * 0.88f)
            close()
        }
        drawPath(
            path = shoulders,
            color = Color.White,
            style = Stroke(width = strokeWidth)
        )
    }
}

@Composable
private fun LockIcon() {
    Canvas(modifier = Modifier.size(20.dp)) {
        val strokeWidth = 1.5.dp.toPx()
        val lockBody = Path().apply {
            moveTo(size.width * 0.22f, size.height * 0.42f)
            lineTo(size.width * 0.78f, size.height * 0.42f)
            lineTo(size.width * 0.78f, size.height * 0.91f)
            lineTo(size.width * 0.22f, size.height * 0.91f)
            close()
        }
        drawPath(
            path = lockBody,
            color = Color.White,
            style = Stroke(width = strokeWidth)
        )
        val shackle = Path().apply {
            moveTo(size.width * 0.34f, size.height * 0.42f)
            lineTo(size.width * 0.34f, size.height * 0.28f)
            quadraticTo(
                size.width / 2f,
                size.height * 0.02f,
                size.width * 0.66f,
                size.height * 0.28f
            )
            lineTo(size.width * 0.66f, size.height * 0.42f)
        }
        drawPath(
            path = shackle,
            color = Color.White,
            style = Stroke(width = strokeWidth)
        )
        drawCircle(
            color = Color.White,
            radius = size.width * 0.035f,
            center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height * 0.63f)
        )
    }
}
