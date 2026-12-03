# Recentes

App minúsculo que dá um **botão de apps recentes** ao celular quando o botão do sistema não funciona
(por exemplo, porque o launcher da Motorola foi removido).

Ele **não** substitui o terceiro botão do sistema (isso o Android só permite ao launcher original).
Ele oferece três atalhos para uma lista própria de apps recentes:

1. **Botão de acessibilidade** na barra de navegação (ao lado dos três botões).
2. **Atalho no painel rápido** (puxe a barra de notificações e edite os blocos).
3. **Ícone do app** "Recentes".

A lista mostra os últimos apps usados (até 12). Tocar abre o app, voltando de onde parou se o Android
não o tiver encerrado. O botão **Limpar** encerra os processos em segundo plano desses apps.

Sem bibliotecas externas, sem internet, sem ler o conteúdo da tela.

---

## 1) Gerar o APK

### Opção A: pelo GitHub (não precisa instalar nada)
1. Crie uma conta em github.com e um repositório novo (pode ser privado).
2. Envie **todo o conteúdo desta pasta** (inclusive a pasta oculta `.github`) com
   *Add file > Upload files*. Se a pasta `.github` não subir, crie o arquivo
   `.github/workflows/build.yml` por *Add file > Create new file* e cole o conteúdo dele.
3. Abra a aba **Actions**, escolha **Build APK** e clique em **Run workflow**
   (ele também roda sozinho a cada envio).
4. Espere uns 3 a 6 minutos. Ao terminar, entre na execução e baixe o artefato **recentes-apk**.
   Dentro tem `app-debug.apk` e, se tudo deu certo, `app-release.apk`.
   Pode usar qualquer um; o de release é um pouco menor e não fica em modo depuração.

### Opção B: Android Studio
1. Instale o Android Studio, escolha **Open** e selecione esta pasta.
2. Espere a sincronização do Gradle (ele baixa o que precisar).
3. Menu **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
   O arquivo fica em `app/build/outputs/apk/debug/app-debug.apk`.

---

## 2) Instalar e configurar (CMD, com o celular conectado)

```
adb install -r app-debug.apk
adb shell appops set app.recentes GET_USAGE_STATS allow
adb shell appops set app.recentes SYSTEM_ALERT_WINDOW allow
```

Ative o serviço de acessibilidade. Primeiro veja o que já está ativo:

```
adb shell settings get secure enabled_accessibility_services
```

- Se o resultado for `null`:
```
adb shell settings put secure enabled_accessibility_services app.recentes/app.recentes.RecentesService
adb shell settings put secure accessibility_enabled 1
```
- Se já houver outro serviço (por exemplo `a.b/c.D`), coloque o novo depois, separado por dois-pontos:
```
adb shell settings put secure enabled_accessibility_services a.b/c.D:app.recentes/app.recentes.RecentesService
```

Também dá para ativar à mão: **Configurações > Acessibilidade > Recentes > Ativar**.

## 3) Usar

- Na barra de navegação deve aparecer o **ícone de acessibilidade** ao lado dos botões. Toque nele.
- Se ele não aparecer, use o bloco **Recentes** no painel rápido ou o ícone do app.
- A primeira vez que o app abrir sem a permissão de uso, ele mostra um botão para concedê-la.

## Problemas comuns

| Sintoma | O que fazer |
|---|---|
| Lista vazia ou pedido de permissão | Rode o comando `GET_USAGE_STATS` acima |
| O botão de acessibilidade não aparece | Use o painel rápido ou o ícone do app |
| Não abre ao tocar no botão | Rode o comando `SYSTEM_ALERT_WINDOW` acima |
| Erro na compilação | Copie a mensagem de erro e envie para o Claude |

## Remover

```
adb uninstall app.recentes
```

## Medir a RAM do app

```
adb shell dumpsys meminfo app.recentes
```
