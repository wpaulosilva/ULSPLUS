# ROADMAP M10.2: o Firestore cria os modelos pelo nome dos campos (toObject), por isso não podem mudar de nome
-keep class upca.example.healthsolutions.ulsplus.models.** { *; }
# linhas do código nos erros, sem mostrar o nome dos ficheiros
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
