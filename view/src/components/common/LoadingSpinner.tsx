export default function LoadingSpinner() {
  return (
    <div className="flex flex-col items-center justify-center py-40 space-y-4">
      <div className="w-12 h-12 border-4 border-blue-600 border-t-transparent rounded-full animate-spin"></div>
      <p className="text-slate-500 font-bold animate-pulse">데이터를 불러오는 중...</p>
    </div>
  );
}
