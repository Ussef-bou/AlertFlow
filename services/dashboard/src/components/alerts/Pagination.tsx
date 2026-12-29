interface Props {
  page: number;
  totalPages: number;
  onChange: (page: number) => void;
}

export function Pagination({ page, totalPages, onChange }: Props) {
  if (totalPages <= 1) return null;

  return (
    <div className="mt-3 flex items-center justify-between text-sm text-gray-600">
      <button
        disabled={page === 0}
        onClick={() => onChange(page - 1)}
        className="rounded border border-gray-300 px-2 py-1 disabled:opacity-40"
      >
        Previous
      </button>
      <span>Page {page + 1} of {totalPages}</span>
      <button
        disabled={page >= totalPages - 1}
        onClick={() => onChange(page + 1)}
        className="rounded border border-gray-300 px-2 py-1 disabled:opacity-40"
      >
        Next
      </button>
    </div>
  );
}
