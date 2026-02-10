import React, { createContext, useContext, useState, useCallback } from 'react';

const STORAGE_KEY = 'moasallim_current_book_id';

interface BudgetBookContextValue {
  currentBookId: number | null;
  setCurrentBookId: (id: number | null) => void;
}

const BudgetBookContext = createContext<BudgetBookContextValue | null>(null);

export function BudgetBookProvider({ children }: { children: React.ReactNode }) {
  const [currentBookId, setCurrentBookIdState] = useState<number | null>(() => {
    const stored = localStorage.getItem(STORAGE_KEY);
    return stored ? Number(stored) : null;
  });

  const setCurrentBookId = useCallback((id: number | null) => {
    setCurrentBookIdState(id);
    if (id !== null) {
      localStorage.setItem(STORAGE_KEY, String(id));
    } else {
      localStorage.removeItem(STORAGE_KEY);
    }
  }, []);

  return (
    <BudgetBookContext.Provider value={{ currentBookId, setCurrentBookId }}>
      {children}
    </BudgetBookContext.Provider>
  );
}

export function useBudgetBookContext() {
  const ctx = useContext(BudgetBookContext);
  if (!ctx) throw new Error('useBudgetBookContext must be used within BudgetBookProvider');
  return ctx;
}
