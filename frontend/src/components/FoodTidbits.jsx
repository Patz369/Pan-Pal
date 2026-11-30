import { useCallback, useEffect, useId, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { fetchFoodTidbit } from '../services/aiService';
import { RecipeIcon } from './RecipeIconButton';
import RecipeTooltip from './RecipeTooltip';

const TABS = ['facts', 'jokes'];
const EMPTY_ENTRY = { text: '', status: 'idle' };

function FoodContentStatus({ status, hasContent }) {
  const { t } = useTranslation();
  if (status === 'error') {
    return <p className="food-panel__status" role="alert">{t('sidePanels.foodData.error')}</p>;
  }
  if (!hasContent) {
    return <p role="status">{t('sidePanels.foodData.loading')}</p>;
  }
  return null;
}

export default function FoodTidbits() {
  const { t } = useTranslation();
  const id = useId();
  const tabs = useRef([]);
  const tabListRef = useRef(null);
  const pending = useRef(new Set());
  const [activeTab, setActiveTab] = useState('facts');
  const [entries, setEntries] = useState({ facts: EMPTY_ENTRY, jokes: EMPTY_ENTRY });

  const activeEntry = entries[activeTab];
  const loading = activeEntry.status === 'idle' || activeEntry.status === 'loading';
  const rollLabel = t(`sidePanels.foodData.${activeTab}.roll`);

  const load = useCallback(async (tab, previousText) => {
    if (pending.current.has(tab)) return;
    pending.current.add(tab);
    try {
      const text = await fetchFoodTidbit(tab, previousText);
      setEntries((current) => ({ ...current, [tab]: { text, status: 'ready' } }));
    } catch {
      setEntries((current) => ({ ...current, [tab]: { ...current[tab], status: 'error' } }));
    } finally {
      pending.current.delete(tab);
    }
  }, []);

  // Sidopanelerna är dolda på mindre skärmar. Hämta första faktan när panelen syns.
  useEffect(() => {
    const observer = new IntersectionObserver(([entry]) => {
      if (entry.isIntersecting) {
        observer.disconnect();
        void load('facts');
      }
    });
    observer.observe(tabListRef.current);
    return () => observer.disconnect();
  }, [load]);

  function selectTab(tab) {
    setActiveTab(tab);
    if (entries[tab].status === 'idle') void load(tab);
  }

  function handleTabKeyDown(event, index) {
    const nextTab = {
      ArrowLeft: (index - 1 + TABS.length) % TABS.length,
      ArrowRight: (index + 1) % TABS.length,
      Home: 0,
      End: TABS.length - 1,
    }[event.key];
    if (nextTab === undefined) return;
    event.preventDefault();
    selectTab(TABS[nextTab]);
    tabs.current[nextTab]?.focus();
  }

  function roll() {
    if (loading) return;
    setEntries((current) => ({ ...current, [activeTab]: { ...activeEntry, status: 'loading' } }));
    void load(activeTab, activeEntry.text);
  }

  return (
    <>
      <div className="food-panel__tabs" role="tablist" aria-label={t('sidePanels.foodData.title')} ref={tabListRef}>
        {TABS.map((tab, index) => (
          <button key={tab} id={`${id}-${tab}-tab`} type="button" role="tab"
            ref={(node) => { tabs.current[index] = node; }}
            aria-controls={`${id}-${tab}`} aria-selected={activeTab === tab}
            tabIndex={activeTab === tab ? 0 : -1} onClick={() => selectTab(tab)}
            onKeyDown={(event) => handleTabKeyDown(event, index)}
          >
            {t(`sidePanels.foodData.${tab}.label`)}
          </button>
        ))}
      </div>
      {TABS.map((tab) => {
        const { text, status } = entries[tab];
        return (
          <div key={tab} className="food-panel__content" id={`${id}-${tab}`} role="tabpanel"
            aria-labelledby={`${id}-${tab}-tab`} hidden={activeTab !== tab} tabIndex={0}
          >
            {text && <p aria-live="polite">{text}</p>}
            <FoodContentStatus status={status} hasContent={Boolean(text)} />
          </div>
        );
      })}
      <div className="food-panel__tools">
        <RecipeTooltip className="recipe-icon-button food-panel__dice" label={rollLabel} content={rollLabel}
          onClick={roll} ariaDisabled={loading}
        >
          <RecipeIcon icon="dice" />
        </RecipeTooltip>
      </div>
    </>
  );
}
