# Testar o ULS+ no Windows

1. Extraia o ZIP para uma pasta curta, por exemplo `C:\ULSdemo`. Ligue um único telemóvel Android 7 ou superior por USB, com depuração USB ativa, e confirme a autorização no telemóvel. Também pode usar um emulador Android já iniciado.
2. Abra **firebase\Iniciar.cmd**. A janela inicia o Firebase local, carrega as 353 fichas, liga as portas 8080 e 9099 por ADB, instala o APK e abre o ULS+ Demo. Mantenha a janela aberta.
3. Toque em **Entrar**. Use **demo@example.test** e **Teste1234** ou crie uma conta de teste. Use exclusivamente dados fictícios.
4. No Início, abra Ajuda, pesquise uma dúvida, ouça um tópico e veja as notícias. Explore Segurança, as perguntas para a consulta e os quizzes.
5. Em Medicação, escolha um exemplo da lista, como Aprovel. Para testar os horários, use um nome fictício e uma hora próxima. Autorize notificações e alarmes exatos. Confira a próxima toma, o histórico, a pausa e a remoção. Confirme se «Adiar» desaparece após dois adiamentos.
6. No Perfil, teste a edição do nome e do prazo, os cuidadores e a saída da conta. Teste a eliminação com uma conta descartável. Evite efetuar chamadas ou enviar mensagens reais.
7. Termine com Ctrl+C e aguarde a exportação para `dados-locais`. Mantenha a pasta para reutilizar a sessão. Se a conta do dispositivo tiver ficado desatualizada, saia e volte a entrar.

A demonstração tem o identificador `upca.example.healthsolutions.ulsplus.demo` e usa os emuladores locais de autenticação e Firestore. A app e os serviços estão incluídos. Notícias, PDF externos e o leitor Google podem precisar de internet e de serviços Google Play. A recuperação da palavra-passe gera uma ligação no emulador. Os dados europeus de demonstração têm zero caixas portuguesas confirmadas. A aplicação contém exemplos educativos por validar.

Para usar apenas o APK, inicie os serviços a partir da raiz do repositório, com Node, Java e Firebase CLI instalados. Num segundo terminal, ligue as portas e instale o APK.

```powershell
firebase emulators:exec --project demo-ulsplus --config firebase/demo.json --only auth,firestore "node firebase/demo.cjs"
```

```powershell
adb reverse tcp:9099 tcp:9099
adb reverse tcp:8080 tcp:8080
adb install -r ULSPLUS-demo.apk
```

Se o dispositivo não aparecer, confirme a ligação de dados e a autorização USB com `adb devices`. Se outra aplicação ocupar uma das portas, feche-a antes de iniciar. Se o Android indicar uma assinatura incompatível, guarde os dados da instalação anterior e use outro dispositivo para testar.
