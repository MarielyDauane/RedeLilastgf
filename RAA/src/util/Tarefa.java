package util;

import javax.swing.SwingWorker;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public final class Tarefa {

    private Tarefa() { }

    public static <T> void executar(Callable<T> trabalho, Consumer<T> sucesso, Consumer<Exception> erro) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return trabalho.call();
            }

            @Override
            protected void done() {
                try {
                    sucesso.accept(get());
                } catch (ExecutionException e) {
                    Throwable causa = e.getCause();
                    erro.accept(causa instanceof Exception ex ? ex : new Exception(causa));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }
}
