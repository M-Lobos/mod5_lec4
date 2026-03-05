package com.lobosmanuel.lec4_async

import android.R
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.lobosmanuel.lec4_async.databinding.ActivityMainBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnStart.setOnClickListener {
            startDownload()
        }
    }

    //Esta variable guarda referencia de la CoRoutine activa, y cancelarla si se desea
    private var downloadJob : Job? = null

    private fun startDownload() {

        downloadJob?.cancel() //Si ya existe una descarga en curso, se cancela

        downloadJob = lifecycleScope.launch(Dispatchers.Main){
            try {
                binding.btnStart.isEnabled = false // deshabilitar boton mientras halla descarga, evitar multiples descargas
                binding.txtComplete.text = "" //limpiar área de mensaje
                binding.txtComplete.text = "¨Preparando para decargar" //despliega mensaje

                /**
                 * Se simula "heavy load", como si fuese una DB o net
                 * El contexto se pasa a Dispatchers.IO, esto nos pasa a un segundo hilo
                 * para no usar el hilo principal, pero una vez comienza esa rutina se
                 * pausa para dar paso al hilo principal nuevamente pasado .3 segundos
                 * */
                withContext(Dispatchers.IO){
                    for ( i in 1 .. 100) {
                        delay(300) //No bloquea el hilo, suspende la coroutine (.3 seg) y libera el hilo (cada .3 segundos)

                        //se vuelve al  hilo principal para actualizar la UI
                        withContext(Dispatchers.Main){
                            binding.progressBar.progress = i
                            binding.txtProgress.text = "Descargando $i%"
                        }
                    }
                }

                binding.txtComplete.text = "¡Descarga Completa!" //salta cuando llega a 100 el for de arriba

            } catch ( e: CancellationException){
                binding.txtComplete.text = "Error en la descarga" //salta la exception, si se cancela manualmente
            } finally {
                //Reestablecemos el botón, independiente si hay éxito o error
                binding.btnStart.isEnabled = true
            }
        }
    }
}