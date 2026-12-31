# Testar o ULS+ no Windows

1. Obtenha a configuração Firebase e compile a variante `debug` conforme o [README](../README.md). Ligue um telemóvel Android 7 ou superior por USB, ative a depuração USB e confirme a autorização.
2. Instale o APK pelo Android Studio ou execute `adb install -r src/app/build/outputs/apk/debug/app-debug.apk` na raiz do repositório.
3. Toque em **Entrar** e use uma conta de teste do projeto partilhado.
4. No Início, abra Ajuda, pesquise uma dúvida e ouça um tópico. Abra também «Notícias da ULSBE», no fim do Início. Explore Segurança, as perguntas para a consulta e os quizzes.
5. Em Medicação, siga o [guião do leitor](TESTE_LEITOR_CAIXA.md) com uma caixa real. Para testar os horários, escolha uma hora próxima e autorize notificações e alarmes exatos. Confira a próxima toma, o histórico, a pausa e a remoção. Confirme se «Adiar» desaparece após dois adiamentos.
6. No Perfil, teste a edição do nome e do prazo, os cuidadores e a saída da conta. Teste a eliminação com uma conta descartável. Evite efetuar chamadas ou enviar mensagens reais.
7. Registe o modelo, a versão do Android, o commit e os resultados. Assinale funcionalidades indisponíveis e os dados ou serviços em falta no [roadmap](../ROADMAP.md).

Se o dispositivo não aparecer, confirme a ligação de dados e a autorização USB com `adb devices`. Se outra aplicação ocupar uma das portas, feche-a antes de iniciar. Se o Android indicar uma assinatura incompatível, guarde os dados da instalação anterior e use outro dispositivo para testar.
