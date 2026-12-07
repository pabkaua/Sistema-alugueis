package com.loja.util;

import com.loja.model.Usuario;
import java.lang.reflect.Field;

public final class UsuarioTestHelper {

    private UsuarioTestHelper() {
    }

    public static void atribuirId(Usuario usuario, String id) {
        try {
            Field campo = Usuario.class.getDeclaredField("id");
            campo.setAccessible(true);
            campo.set(usuario, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(
                    "Erro ao atribuir ID ao usuário de teste", e);
        }
    }
}