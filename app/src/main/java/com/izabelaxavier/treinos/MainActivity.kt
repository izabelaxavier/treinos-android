
package com.izabelaxavier.treinos

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.izabelaxavier.treinos.data.Exercicio
import com.izabelaxavier.treinos.data.ExercicioDia
import com.izabelaxavier.treinos.data.ExercicioDiaRequest
import com.izabelaxavier.treinos.data.RetrofitClient
import com.izabelaxavier.treinos.ui.theme.*
import kotlinx.coroutines.launch

private val diasSemana = listOf(
    "SEGUNDA", "TERCA", "QUARTA", "QUINTA",
    "SEXTA", "SABADO", "DOMINGO"
)

private val FundoCard = Color(0xFF1C2922)
private val VerdeDestaque = Color(0xFF9DBD83)
private val VerdeEscuro = Color(0xFF263B2D)
private val TextoSecundario = Color(0xFFB8C4BA)

private fun nomeDia(dia: String): String {
    return when (dia) {
        "SEGUNDA" -> "Segunda-feira"
        "TERCA" -> "Terça-feira"
        "QUARTA" -> "Quarta-feira"
        "QUINTA" -> "Quinta-feira"
        "SEXTA" -> "Sexta-feira"
        "SABADO" -> "Sábado"
        "DOMINGO" -> "Domingo"
        else -> dia
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TreinoTheme {
                AppTreinos()
            }
        }
    }
}

@Composable
fun AppTreinos() {
    var telaAtual by remember { mutableStateOf("lista") }

    var exercicios by remember {
        mutableStateOf<List<Exercicio>>(emptyList())
    }

    var exercicioSelecionado by remember {
        mutableStateOf<Exercicio?>(null)
    }

    var associacoes by remember {
        mutableStateOf<List<ExercicioDia>>(emptyList())
    }

    var diaSelecionado by remember {
        mutableStateOf("SEGUNDA")
    }

    var carregando by remember { mutableStateOf(false) }
    var carregandoDia by remember { mutableStateOf(false) }

    var mensagemErro by remember { mutableStateOf("") }
    var mensagemErroDia by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    LaunchedEffect(telaAtual) {
        if (telaAtual == "lista" || telaAtual == "semanal") {
            carregando = true
            mensagemErro = ""

            try {
                exercicios = RetrofitClient.api.listarExercicios()
            } catch (e: Exception) {
                Log.e("API_TREINOS", "Erro ao carregar exercícios", e)
                mensagemErro = "Não foi possível carregar os exercícios: ${e.message}"
            } finally {
                carregando = false
            }
        }
    }

    LaunchedEffect(telaAtual, diaSelecionado) {
        if (telaAtual == "semanal") {
            carregandoDia = true
            mensagemErroDia = ""

            try {
                associacoes =
                    RetrofitClient.api.listarExerciciosPorDia(diaSelecionado)
            } catch (e: Exception) {
                Log.e("API_TREINOS", "Erro ao carregar exercícios do dia", e)
                mensagemErroDia = "Não foi possível carregar este dia: ${e.message}"
                associacoes = emptyList()
            } finally {
                carregandoDia = false
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = PretoEsverdeado
    ) {
        when (telaAtual) {
            "lista" -> {
                TelaPrincipal(
                    exercicios = exercicios,
                    carregando = carregando,
                    mensagemErro = mensagemErro,
                    onAdicionar = { telaAtual = "cadastro" },
                    onOrganizar = { telaAtual = "semanal" },
                    onAbrirDetalhes = { exercicio ->
                        exercicioSelecionado = exercicio
                        telaAtual = "detalhes"
                    }
                )
            }

            "detalhes" -> {
                exercicioSelecionado?.let { exercicio ->
                    TelaDetalhesExercicio(
                        exercicio = exercicio,
                        onVoltar = { telaAtual = "lista" }
                    )
                } ?: run {
                    telaAtual = "lista"
                }
            }

            "cadastro" -> {
                TelaCadastro(
                    onVoltar = { telaAtual = "lista" },
                    onSalvar = { nome, grupo, descricao ->
                        scope.launch {
                            try {
                                RetrofitClient.api.cadastrarExercicio(
                                    Exercicio(
                                        nome = nome,
                                        grupoMuscular = grupo,
                                        descricao = descricao
                                    )
                                )

                                mensagemErro = ""
                                telaAtual = "lista"
                            } catch (e: Exception) {
                                Log.e("API_TREINOS", "Erro ao cadastrar exercício", e)
                                mensagemErro = "Erro ao cadastrar exercício: ${e.message}"
                            }
                        }
                    }
                )
            }

            "semanal" -> {
                TelaSemanal(
                    exercicios = exercicios,
                    associacoes = associacoes,
                    diaSelecionado = diaSelecionado,
                    carregando = carregando || carregandoDia,
                    mensagemErro = mensagemErroDia,
                    onVoltar = { telaAtual = "lista" },
                    onSelecionarDia = { diaSelecionado = it },
                    onAdicionar = { exercicio ->
                        scope.launch {
                            try {
                                val id = exercicio.id

                                if (id != null) {
                                    RetrofitClient.api.adicionarExercicioAoDia(
                                        ExercicioDiaRequest(
                                            exercicioId = id,
                                            diaSemana = diaSelecionado
                                        )
                                    )

                                    associacoes =
                                        RetrofitClient.api.listarExerciciosPorDia(
                                            diaSelecionado
                                        )
                                    mensagemErroDia = ""
                                }
                            } catch (e: Exception) {
                                Log.e("API_TREINOS", "Erro ao adicionar exercício ao dia", e)
                                mensagemErroDia =
                                    "Não foi possível adicionar. Verifique se ele já está nesse dia."
                            }
                        }
                    },
                    onRemover = { associacao ->
                        scope.launch {
                            try {
                                RetrofitClient.api.removerExercicioDoDia(
                                    associacao.id
                                )

                                associacoes =
                                    RetrofitClient.api.listarExerciciosPorDia(
                                        diaSelecionado
                                    )
                            } catch (e: Exception) {
                                Log.e("API_TREINOS", "Erro ao remover exercício", e)
                                mensagemErroDia =
                                    "Não foi possível remover o exercício."
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun TelaPrincipal(
    exercicios: List<Exercicio>,
    carregando: Boolean,
    mensagemErro: String,
    onAdicionar: () -> Unit,
    onOrganizar: () -> Unit,
    onAbrirDetalhes: (Exercicio) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = VerdeEscuro,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "T",
                        color = VerdeDestaque,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "TREINOS",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )

                Text(
                    text = "ROTINA • FOCO • EVOLUÇÃO",
                    color = VerdeDestaque,
                    fontSize = 9.sp,
                    letterSpacing = 1.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "SEU ESPAÇO DE TREINO",
            color = VerdeDestaque,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.8.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Sua evolução\ncomeça aqui.",
            color = Color.White,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Organize seus exercícios e construa uma rotina do seu jeito.",
            color = TextoSecundario,
            fontSize = 14.sp,
            lineHeight = 21.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = VerdeEscuro),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "PLANEJE SUA ROTINA",
                    color = VerdeDestaque,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Sua semana,\nseu ritmo.",
                    color = Color.White,
                    fontSize = 25.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Distribua seus exercícios ao longo dos sete dias.",
                    color = Color(0xFFD1DCCF),
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onOrganizar,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerdeDestaque,
                        contentColor = Color(0xFF172219)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(
                        horizontal = 20.dp,
                        vertical = 12.dp
                    )
                ) {
                    Text(
                        text = "Organizar minha semana  →",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = FundoCard)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = VerdeEscuro
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "+",
                            color = VerdeDestaque,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Light
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Novo exercício",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    Text(
                        text = "Adicione ao seu catálogo",
                        color = TextoSecundario,
                        fontSize = 12.sp
                    )
                }

                TextButton(onClick = onAdicionar) {
                    Text(
                        text = "Adicionar",
                        color = VerdeDestaque,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SEUS TREINOS",
                    color = VerdeDestaque,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Catálogo de exercícios",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Surface(
                color = VerdeEscuro,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "${exercicios.size} exercícios",
                    color = VerdeDestaque,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(
                        horizontal = 11.dp,
                        vertical = 8.dp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when {
            carregando -> {
                CircularProgressIndicator(
                    color = VerdeDestaque,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            mensagemErro.isNotBlank() -> {
                Text(text = mensagemErro, color = Color(0xFFFF8A80))
            }

            exercicios.isEmpty() -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = FundoCard)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Seu catálogo está vazio",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Adicione seu primeiro exercício para começar.",
                            color = TextoSecundario,
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        TextButton(onClick = onAdicionar) {
                            Text(
                                text = "+ Adicionar exercício",
                                color = VerdeDestaque
                            )
                        }
                    }
                }
            }

            else -> {
                exercicios.forEach { exercicio ->
                    CardExercicio(
                        exercicio = exercicio,
                        onClick = { onAbrirDetalhes(exercicio) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "TREINOS • SUA ROTINA, SEU PROGRESSO",
            color = Color(0xFF718176),
            fontSize = 9.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun CardExercicio(
    exercicio: Exercicio,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = FundoCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(12.dp),
                color = VerdeEscuro
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "•",
                        color = VerdeDestaque,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(13.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercicio.nome,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    color = VerdeEscuro,
                    shape = RoundedCornerShape(7.dp)
                ) {
                    Text(
                        text = exercicio.grupoMuscular,
                        color = VerdeDestaque,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(
                            horizontal = 9.dp,
                            vertical = 5.dp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "›",
                color = VerdeDestaque,
                fontSize = 30.sp,
                fontWeight = FontWeight.Light
            )
        }
    }
}

@Composable
fun TelaDetalhesExercicio(
    exercicio: Exercicio,
    onVoltar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        TextButton(onClick = onVoltar) {
            Text(
                text = "← Voltar ao catálogo",
                color = VerdeDestaque
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Surface(
            modifier = Modifier.size(64.dp),
            shape = RoundedCornerShape(18.dp),
            color = VerdeEscuro
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "T",
                    color = VerdeDestaque,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "DETALHES DO EXERCÍCIO",
            color = VerdeDestaque,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = exercicio.nome,
            color = Color.White,
            fontSize = 30.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            color = VerdeEscuro,
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = exercicio.grupoMuscular,
                color = VerdeDestaque,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(
                    horizontal = 14.dp,
                    vertical = 9.dp
                )
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = FundoCard
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Sobre o exercício",
                    color = VerdeDestaque,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (!exercicio.descricao.isNullOrBlank()) {
                    Text(
                        text = exercicio.descricao,
                        color = TextoSecundario,
                        fontSize = 15.sp,
                        lineHeight = 24.sp
                    )
                } else {
                    Text(
                        text = "Nenhuma descrição foi cadastrada para este exercício.",
                        color = TextoSecundario,
                        fontSize = 14.sp,
                        lineHeight = 22.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "TREINOS • SUA ROTINA, SEU PROGRESSO",
            color = Color(0xFF718176),
            fontSize = 9.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
fun TelaCadastro(
    onVoltar: () -> Unit,
    onSalvar: (String, String, String) -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var grupoMuscular by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }

    var erro by remember { mutableStateOf("") }
    var salvando by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    val coresCampos = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedContainerColor = Color(0xFF263B2D),
        unfocusedContainerColor = Color(0xFF263B2D),
        cursorColor = VerdeDestaque,
        focusedBorderColor = VerdeDestaque,
        unfocusedBorderColor = Color(0xFF52665A),
        focusedLabelColor = VerdeDestaque,
        unfocusedLabelColor = TextoSecundario,
        focusedLeadingIconColor = VerdeDestaque,
        unfocusedLeadingIconColor = TextoSecundario
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        TextButton(
            onClick = onVoltar,
            contentPadding = PaddingValues(horizontal = 0.dp)
        ) {
            Text(
                text = "← Voltar",
                color = VerdeDestaque,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "SEU CATÁLOGO",
            color = VerdeDestaque,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.8.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Adicionar\nexercício",
            color = Color.White,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Cadastre um novo exercício para montar sua rotina de treinos.",
            color = TextoSecundario,
            fontSize = 14.sp,
            lineHeight = 21.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = FundoCard
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = VerdeEscuro
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "+",
                                color = VerdeDestaque,
                                fontSize = 27.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Informações do exercício",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Preencha os dados abaixo",
                            color = TextoSecundario,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "NOME DO EXERCÍCIO",
                    color = VerdeDestaque,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    placeholder = {
                        Text("Ex.: Supino reto", color = TextoSecundario)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = coresCampos
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "GRUPO MUSCULAR",
                    color = VerdeDestaque,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = grupoMuscular,
                    onValueChange = { grupoMuscular = it },
                    placeholder = {
                        Text("Ex.: Peito", color = TextoSecundario)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = coresCampos
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "DESCRIÇÃO",
                    color = VerdeDestaque,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = descricao,
                    onValueChange = { descricao = it },
                    placeholder = {
                        Text("Descreva o exercício...", color = TextoSecundario)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = coresCampos
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "A descrição é opcional.",
                    color = TextoSecundario,
                    fontSize = 11.sp
                )

                if (erro.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = erro,
                        color = Color(0xFFFF8A80),
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (nome.isBlank() || grupoMuscular.isBlank()) {
                            erro = "Preencha o nome e o grupo muscular."
                        } else {
                            erro = ""
                            salvando = true

                            scope.launch {
                                try {
                                    onSalvar(
                                        nome.trim(),
                                        grupoMuscular.trim(),
                                        descricao.trim()
                                    )
                                } finally {
                                    salvando = false
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    enabled = !salvando,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerdeDestaque,
                        contentColor = Color(0xFF172219),
                        disabledContainerColor = VerdeEscuro,
                        disabledContentColor = TextoSecundario
                    )
                ) {
                    Text(
                        text = if (salvando) "Salvando..." else "Salvar exercício",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "TREINOS • SUA ROTINA, SEU PROGRESSO",
            color = Color(0xFF718176),
            fontSize = 9.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun TelaSemanal(
    exercicios: List<Exercicio>,
    associacoes: List<ExercicioDia>,
    diaSelecionado: String,
    carregando: Boolean,
    mensagemErro: String,
    onVoltar: () -> Unit,
    onSelecionarDia: (String) -> Unit,
    onAdicionar: (Exercicio) -> Unit,
    onRemover: (ExercicioDia) -> Unit
) {
    var menuAberto by remember { mutableStateOf(false) }

    var exercicioSelecionado by remember {
        mutableStateOf<Exercicio?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        TextButton(
            onClick = onVoltar,
            contentPadding = PaddingValues(horizontal = 0.dp)
        ) {
            Text(
                text = "← Voltar ao catálogo",
                color = VerdeDestaque,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "ORGANIZAÇÃO",
            color = VerdeDestaque,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.8.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Minha semana",
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Escolha um dia e organize os exercícios da sua rotina.",
            color = TextoSecundario,
            fontSize = 14.sp,
            lineHeight = 21.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = FundoCard)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Text(
                    text = "SELECIONE O DIA",
                    color = VerdeDestaque,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.3.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    diasSemana.forEach { dia ->
                        val selecionado = dia == diaSelecionado

                        val nomeCurto = when (dia) {
                            "SEGUNDA" -> "SEG"
                            "TERCA" -> "TER"
                            "QUARTA" -> "QUA"
                            "QUINTA" -> "QUI"
                            "SEXTA" -> "SEX"
                            "SABADO" -> "SÁB"
                            else -> "DOM"
                        }

                        Surface(
                            onClick = {
                                onSelecionarDia(dia)
                                exercicioSelecionado = null
                            },
                            shape = RoundedCornerShape(11.dp),
                            color = if (selecionado) VerdeDestaque else VerdeEscuro,
                            modifier = Modifier.width(48.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = nomeCurto,
                                    color = if (selecionado) {
                                        Color(0xFF172219)
                                    } else {
                                        TextoSecundario
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "TREINO DO DIA",
                    color = VerdeDestaque,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = nomeDia(diaSelecionado),
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Surface(
                color = VerdeEscuro,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "${associacoes.size} exercícios",
                    color = VerdeDestaque,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(
                        horizontal = 11.dp,
                        vertical = 8.dp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = FundoCard)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Text(
                    text = "ADICIONAR EXERCÍCIO",
                    color = VerdeDestaque,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.3.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Monte seu treino",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Selecione um exercício do seu catálogo para incluir neste dia.",
                    color = TextoSecundario,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box {
                    OutlinedButton(
                        onClick = { menuAberto = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            Color(0xFF52665A)
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = exercicioSelecionado?.let {
                                    "${it.nome} • ${it.grupoMuscular}"
                                } ?: "Selecionar exercício",
                                color = if (exercicioSelecionado == null) {
                                    TextoSecundario
                                } else {
                                    Color.White
                                },
                                modifier = Modifier.weight(1f)
                            )

                            Text(
                                text = "⌄",
                                color = VerdeDestaque,
                                fontSize = 20.sp
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = menuAberto,
                        onDismissRequest = { menuAberto = false }
                    ) {
                        exercicios.forEach { exercicio ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = exercicio.nome,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = exercicio.grupoMuscular,
                                            fontSize = 12.sp,
                                            color = TextoSecundario
                                        )
                                    }
                                },
                                onClick = {
                                    exercicioSelecionado = exercicio
                                    menuAberto = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        exercicioSelecionado?.let {
                            onAdicionar(it)
                            exercicioSelecionado = null
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    enabled = exercicioSelecionado != null,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerdeDestaque,
                        contentColor = Color(0xFF172219),
                        disabledContainerColor = VerdeEscuro,
                        disabledContentColor = TextoSecundario
                    )
                ) {
                    Text(
                        text = "＋  Adicionar ao dia",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = "EXERCÍCIOS ORGANIZADOS",
            color = VerdeDestaque,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        when {
            carregando -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = VerdeDestaque)
                }
            }

            mensagemErro.isNotBlank() -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = FundoCard)
                ) {
                    Text(
                        text = mensagemErro,
                        color = Color(0xFFFF8A80),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            associacoes.isEmpty() -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = FundoCard)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = VerdeEscuro
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "＋",
                                    color = VerdeDestaque,
                                    fontSize = 27.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Dia livre por enquanto",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Adicione exercícios acima para montar seu treino deste dia.",
                            color = TextoSecundario,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            else -> {
                associacoes.forEachIndexed { index, associacao ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = FundoCard
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(15.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(38.dp),
                                shape = RoundedCornerShape(11.dp),
                                color = VerdeEscuro
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${index + 1}",
                                        color = VerdeDestaque,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = associacao.exercicio.nome,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(5.dp))

                                Surface(
                                    color = VerdeEscuro,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = associacao.exercicio.grupoMuscular,
                                        color = VerdeDestaque,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(
                                            horizontal = 8.dp,
                                            vertical = 4.dp
                                        )
                                    )
                                }
                            }

                            TextButton(
                                onClick = { onRemover(associacao) },
                                contentPadding = PaddingValues(
                                    horizontal = 8.dp,
                                    vertical = 6.dp
                                )
                            ) {
                                Text(
                                    text = "Remover",
                                    color = Color(0xFFFF8A80),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "TREINOS • SUA ROTINA, SEU PROGRESSO",
            color = Color(0xFF718176),
            fontSize = 9.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}
