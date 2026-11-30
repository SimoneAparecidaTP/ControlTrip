# Backup e restauração do ControlTrip

A rotina usa `pg_dump -Fc`, formato custom do PostgreSQL compatível com restauração seletiva pelo `pg_restore`. O script do projeto faz uma restauração completa em um banco separado, preservando o banco original.

## Executar

Com o PostgreSQL local e os logins preparados, interrompa alterações na aplicação durante a comparação. Na raiz do projeto:

```powershell
.\scripts\Backup-Restore.ps1
```

Para salvar também o resumo da conferência:

```powershell
.\scripts\Backup-Restore.ps1 -ResultadoJson '.\docs\evidencias\backup-restore.json'
```

O script:

1. Gera o dump diretamente em `backups/`.
2. Cria um banco com nome único `controltrip_restore_DATA_HORA_IDENTIFICADOR`.
3. Executa `pg_restore --no-owner --exit-on-error` nesse banco.
4. Compara as contagens de viagens, despesas, linhas da view, auditorias, gatilhos e procedures e a permissão de leitura da view pelo grupo de consulta.
5. Mantém o dump e o banco restaurado disponíveis para conferência.

Se houver gravações entre o backup e a comparação, as contagens podem divergir. A comparação verifica esses indicadores, não a igualdade de cada valor de todas as linhas. O teste de integração complementa a conferência funcional no banco restaurado.

## Restaurar em outra máquina

O backup de um banco não inclui a criação dos papéis globais do cluster. Prepare os grupos e logins no servidor de destino antes de restaurar os privilégios. Recrie os acessos com senhas locais, sem versioná-las ou enviá-las junto com o dump.

Os dumps ficam fora do Git. Cada integrante pode reconstruir o ambiente de desenvolvimento pelos scripts e dados fictícios do projeto; os dados cadastrados em uma máquina não aparecem automaticamente nas outras.

## Evidência disponível

`evidencias/backup-restore.json` registra o resultado local aprovado em 29/11/2026. As assinaturas original e restaurada coincidiram naquela execução. As contagens e o nome do banco nesse arquivo são históricos.

Implementação: `scripts/Backup-Restore.ps1`. O roteiro `scripts/Verificar-Entrega.ps1` usa a restauração para executar o aceite completo em um banco separado.
