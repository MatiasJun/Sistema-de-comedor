type Tab = {
  label: string;
};

interface Props {
  tabs: Tab[];
  activeTab: number;
  setActiveTab: (tabIndex: number) => void;
}

export default function Tabs({ tabs, activeTab, setActiveTab }: Props) {
  return (
    <div className="border-b border-slate-200 dark:border-slate-800">
      <nav aria-label="Tabs" className="flex gap-8">
        {tabs.map((tab, idx) => (
          <button
            key={idx}
            onClick={() => setActiveTab(idx)}
            className={`pb-4 px-1 border-b-2 font-semibold ${
              activeTab === idx
                ? "border-primary text-primary"
                : "border-transparent text-slate-500 dark:text-slate-400 hover:text-primary hover:border-primary/50"
            }`}
          >
            {tab.label}
          </button>
        ))}
      </nav>
    </div>
  );
}
