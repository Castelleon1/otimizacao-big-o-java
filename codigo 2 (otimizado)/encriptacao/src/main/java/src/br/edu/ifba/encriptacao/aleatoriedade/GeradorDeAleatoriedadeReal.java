package src.br.edu.ifba.encriptacao.aleatoriedade;

// import java.awt.image.BufferedImage;
// import java.io.ByteArrayOutputStream;
// import java.io.IOException;
import java.security.SecureRandom;

// import javax.imageio.ImageIO;

import org.bytedeco.javacpp.Loader;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.Frame;
// import org.bytedeco.javacv.Java2DFrameConverter;

import src.br.edu.ifba.encriptacao.excecoes.FalhaGeracaoDeChaves;

public class GeradorDeAleatoriedadeReal extends SecureRandom {
    private static int TENTATIVAS_CAPTURA_DE_QUADRO = 100;

    private FFmpegFrameGrabber grabber;

    public GeradorDeAleatoriedadeReal(String caminhoVideo) throws FalhaGeracaoDeChaves {
        Loader.load(org.bytedeco.opencv.global.opencv_core.class);

        grabber = new FFmpegFrameGrabber(caminhoVideo);
        try {
            grabber.start();
        } catch (Exception e) {
            throw new FalhaGeracaoDeChaves("falha de inicialização: " + e.getMessage());
        }
    }

    private Frame proximoQuadro() throws FalhaGeracaoDeChaves {
        Frame quadro = null;

        try {
            quadro = grabber.grab();
        } catch (Exception e) {
            throw new FalhaGeracaoDeChaves("falha de inicialização: " + e.getMessage());
        }

        return quadro;
    }

    // private BufferedImage proximaImage() throws FalhaGeracaoDeChaves {
    //     BufferedImage imagem = null;

    //     Java2DFrameConverter conversor = new Java2DFrameConverter();
    //     int tentativas = 0;
    //     do {
    //         tentativas++;

    //         Frame quadro = proximoQuadro();
    //         imagem = conversor.convert(quadro);
    //     } while ((imagem == null) && (tentativas < TENTATIVAS_CAPTURA_DE_QUADRO));

    //     conversor.close();

    //     return imagem;
    // }    
    @Override
    public int nextInt() {
        int val = 0;

        int[] aleatoriedade = getAleatoriedade();
        if (aleatoriedade != null && aleatoriedade.length >= 4) {
            val |= aleatoriedade[0] << 24;
            val |= aleatoriedade[1] << 16;
            val |= aleatoriedade[2] << 8;
            val |= aleatoriedade[3];
        }

        return val;
    }

    @Override
    public long nextLong() {
        long val = 0;

        int[] aleatoriedade = getAleatoriedade();
        if (aleatoriedade != null && aleatoriedade.length >= 8) {
            val |= (long) aleatoriedade[0] << 56;
            val |= (long) aleatoriedade[1] << 48;
            val |= (long) aleatoriedade[3] << 40;
            val |= (long) aleatoriedade[4] << 32;
            val |= (long) aleatoriedade[5] << 24;
            val |= (long) aleatoriedade[6] << 16;
            val |= (long) aleatoriedade[7] << 8;
            val |= (long) aleatoriedade[8];
        }

        return val;
    }

    // Complexidade: O(N) onde N é o limite de amostras de áudio processadas. Lê as frequências das ondas sonoras do MP3 e converte em entropia.
    private int[] getAleatoriedade() {
        int[] aleatoriedade = null;

        try {
            int tentativas = 0;
            Frame quadro = null;
            
            // Tenta pular para um quadro de áudio válido
            do {
                tentativas++;
                quadro = proximoQuadro();
            } while ((quadro == null || quadro.samples == null) && (tentativas < TENTATIVAS_CAPTURA_DE_QUADRO));

            // Se achou som, extrai a amplitude da onda sonora
            if (quadro != null && quadro.samples != null && quadro.samples.length > 0) {
                java.nio.Buffer buffer = quadro.samples[0]; // Pega o canal de áudio principal
                int limiteDeOndas = Math.min(1024, buffer.capacity()); // Pega até 1024 ondas do milissegundo
                
                aleatoriedade = new int[limiteDeOndas];
                
                for (int i = 0; i < limiteDeOndas; i++) {
                    if (buffer instanceof java.nio.ShortBuffer) {
                        aleatoriedade[i] = Math.abs(((java.nio.ShortBuffer) buffer).get(i)) & 0xff;
                    } else if (buffer instanceof java.nio.FloatBuffer) {
                        aleatoriedade[i] = Math.abs((int)(((java.nio.FloatBuffer) buffer).get(i) * 10000)) & 0xff;
                    } else if (buffer instanceof java.nio.ByteBuffer) {
                        aleatoriedade[i] = Math.abs(((java.nio.ByteBuffer) buffer).get(i)) & 0xff;
                    }
                }
            } else {
                // Preenchimento de segurança caso o arquivo de áudio termine
                aleatoriedade = new int[] { 1, 2, 3, 4, 5, 6, 7, 8 }; 
            }
            
        } catch (FalhaGeracaoDeChaves e) {
            e.printStackTrace();
        }

        return aleatoriedade;
    }

    public void finalizar() throws FalhaGeracaoDeChaves {
        try {
            grabber.stop();
            grabber.release();
        } catch (Exception e) {
            throw new FalhaGeracaoDeChaves("falha finalizando: " + e.getMessage());
        }
    }

}
