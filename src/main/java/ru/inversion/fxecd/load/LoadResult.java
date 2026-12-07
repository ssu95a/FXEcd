package ru.inversion.fxecd.load;

/** Bounded, per-operation result; no per-contract collection is retained. */
public final class LoadResult {
    public enum Status { SUCCESS, PARTIAL_SUCCESS, REJECTED, FAILED, UNKNOWN, EMPTY }

    private int committed;
    private int rejected;
    private int unknown;
    private Exception failure;
    private String lastInfo;

    LoadResult() {}

    void record(LoadTransaction.Outcome outcome) {
        if (outcome.reply != null)
            lastInfo = outcome.reply.info;
        switch (outcome.state) {
            case COMMITTED: committed++; break;
            case REJECTED: rejected++; break;
            case UNKNOWN: unknown++; break;
            case FAILED: break;
            default: throw new AssertionError(outcome.state);
        }
    }

    void fail(Exception ex) {
        failure = ex;
    }

    public int getCommitted() { return committed; }
    public int getRejected() { return rejected; }
    public int getUnknown() { return unknown; }
    public Exception getFailure() { return failure; }
    public String getLastInfo() { return lastInfo; }

    public Status getStatus() {
        if (unknown != 0)
            return Status.UNKNOWN;
        if (committed != 0)
            return rejected != 0 || failure != null ? Status.PARTIAL_SUCCESS : Status.SUCCESS;
        if (failure != null)
            return Status.FAILED;
        return rejected != 0 ? Status.REJECTED : Status.EMPTY;
    }

    /** Manual creation must never report a rejected or uncertain contract as saved. */
    public boolean isSingleCommitted() {
        return committed == 1 && rejected == 0 && unknown == 0;
    }

    public String describe() {
        StringBuilder text = new StringBuilder("\nРезультат операции: ");
        switch (getStatus()) {
            case SUCCESS: text.append("Успешно"); break;
            case PARTIAL_SUCCESS: text.append("Частично успешно. Уже загруженные договоры не повторять."); break;
            case REJECTED: text.append("Договоры отклонены сервером"); break;
            case FAILED: text.append("Техническая ошибка"); break;
            case UNKNOWN: text.append("Исход транзакции неизвестен. Не повторять загрузку до проверки БД."); break;
            case EMPTY: text.append("Нет договоров для загрузки"); break;
            default: throw new AssertionError(getStatus());
        }
        text.append("\nПодтверждено: ").append(committed)
            .append("; отклонено: ").append(rejected)
            .append("; неопределённо: ").append(unknown);
        if (lastInfo != null && !lastInfo.isEmpty())
            text.append("\nПоследний ответ сервера: ").append(lastInfo);
        if (failure != null)
            text.append("\nОшибка: ").append(failure);
        return text.toString();
    }
}
