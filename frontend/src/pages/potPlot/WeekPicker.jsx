import { useEffect, useEffectEvent, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { mondayOf, weekLabel } from './calendar';

const dateEditKeys = ['ArrowLeft', 'ArrowRight', 'ArrowUp', 'ArrowDown', 'Backspace', 'Delete'];

export default function WeekPicker({ weekStartDate, locale, onApply }) {
  const { t } = useTranslation();
  const input = useRef(null);
  const committed = useRef(null);
  const typing = useRef(false);
  const [showDateInput, setShowDateInput] = useState(false);

  useEffect(() => {
    // Synka en matsedel som öppnas utifrån. Ett eget val får behålla den valda veckodagen.
    if (committed.current?.monday !== weekStartDate) {
      input.current.value = weekStartDate;
      committed.current = { date: weekStartDate, monday: weekStartDate };
    }
  }, [weekStartDate]);

  function applyDate() {
    const control = input.current;
    if (!control.valueAsDate || !control.validity.valid) return false;
    const monday = mondayOf(control.valueAsDate);
    committed.current = { date: control.value, monday };
    onApply(monday);
    return true;
  }

  const commitPickerChoice = useEffectEvent(() => {
    if (!typing.current) applyDate();
  });

  useEffect(() => {
    const control = input.current;
    // I den inbyggda kalendern kan input vara ett preliminärt val. change kommer när valet är klart.
    function handleChange() { commitPickerChoice(); }
    control.addEventListener('change', handleChange);
    return () => control.removeEventListener('change', handleChange);
  }, []);

  function stopTyping(apply) {
    if (!typing.current) return;
    if (!apply || !applyDate()) input.current.value = committed.current.date;
    typing.current = false;
    setShowDateInput(false);
  }

  function openCalendar(event) {
    const control = input.current;
    if (!control.showPicker) return;
    try {
      stopTyping(false);
      control.showPicker();
      event.preventDefault();
    } catch {
      // Låt webbläsarens egen kalenderknapp ta hand om klicket om showPicker saknas.
    }
  }

  function handleKeyDown(event) {
    if (event.key === 'Escape' && typing.current) {
      event.preventDefault();
      event.stopPropagation();
      stopTyping(false);
    } else if (event.key === 'Enter' && typing.current) {
      event.preventDefault();
      stopTyping(true);
    } else if ((event.altKey && event.key === 'ArrowDown') || event.key === 'Enter' || event.key === ' ') {
      openCalendar(event);
    } else if (dateEditKeys.includes(event.key) || /^\d$/.test(event.key)) {
      typing.current = true;
      setShowDateInput(true);
    }
  }

  return (
    <label className="pot-date pot-week-picker pot-screen-only" data-typing={showDateInput}>
      <span className="pot-week-interval" aria-live="polite">{weekLabel(weekStartDate, locale)}</span>
      <input ref={input} type="date" aria-label={t('potPlot.week')} required
        min="0001-01-01" max="9999-12-31"
        onClick={openCalendar} onKeyDown={handleKeyDown} onBlur={() => stopTyping(true)} />
    </label>
  );
}
