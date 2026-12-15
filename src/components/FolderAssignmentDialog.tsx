import React, { useState } from 'react';
import { FolderPlus, X } from 'lucide-react';
import type { FolderWithCount } from '../types/pakpak';

export const FolderAssignmentDialog: React.FC<{
  folders: FolderWithCount[];
  selectedFolderIds: string[];
  onSaveFolders: (folderIds: string[]) => void;
  onCreateFolder: (name: string) => void;
  onDismiss: () => void;
}> = ({ folders, selectedFolderIds, onSaveFolders, onCreateFolder, onDismiss }) => {
  const [checkedIds, setCheckedIds] = useState<string[]>(selectedFolderIds);
  const [newName, setNewName] = useState('');

  const toggleId = (id: string) => {
    setCheckedIds((prev) =>
      prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id],
    );
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
      onClick={onDismiss}
    >
      <div
        className="w-full max-w-md rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-5 space-y-4 shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between">
          <h3 className="text-lg font-bold text-[#1C1714] dark:text-[#F7F2EA]">
            Simpan ke Folder Koleksi
          </h3>
          <button
            type="button"
            onClick={onDismiss}
            className="p-1.5 rounded-xl hover:bg-[#F1EAE0] dark:hover:bg-[#28211D]"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <div className="flex gap-2">
          <input
            type="text"
            value={newName}
            onChange={(e) => setNewName(e.target.value)}
            placeholder="Buat folder baru..."
            className="flex-1 rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F] px-3 py-2 text-sm"
          />
          <button
            type="button"
            disabled={!newName.trim()}
            onClick={() => {
              onCreateFolder(newName);
              setNewName('');
            }}
            className="inline-flex items-center gap-1.5 rounded-xl bg-[#FAF0D4] dark:bg-[#3E300B] text-[#7D5E08] dark:text-[#E3BE4B] px-3 py-2 text-xs font-semibold disabled:opacity-50"
          >
            <FolderPlus className="w-4 h-4" />
            Buat
          </button>
        </div>

        <div className="max-h-56 overflow-y-auto space-y-2">
          {folders.length === 0 ? (
            <p className="text-xs text-[#685B52] dark:text-[#B8ACA2] py-4 text-center">
              Belum ada folder. Buat folder baru di atas untuk mengelompokkan kutipan.
            </p>
          ) : (
            folders.map(({ folder, itemCount }) => {
              const checked = checkedIds.includes(folder.id);
              return (
                <label
                  key={folder.id}
                  className="flex items-center justify-between rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] p-3 cursor-pointer hover:bg-[#F1EAE0]/60 dark:hover:bg-[#28211D]"
                >
                  <div className="flex items-center gap-3 min-w-0">
                    <input
                      type="checkbox"
                      checked={checked}
                      onChange={() => toggleId(folder.id)}
                      className="w-4 h-4 accent-[#9E1B1E]"
                    />
                    <span className="text-sm font-medium text-[#1C1714] dark:text-[#F7F2EA] truncate">
                      {folder.name}
                    </span>
                  </div>
                  <span className="text-xs text-[#685B52] dark:text-[#B8ACA2] tabular-nums">
                    {itemCount}
                  </span>
                </label>
              );
            })
          )}
        </div>

        <div className="flex justify-end gap-2 pt-1">
          <button
            type="button"
            onClick={onDismiss}
            className="px-4 py-2 rounded-xl text-xs font-semibold text-[#685B52] dark:text-[#B8ACA2]"
          >
            Batal
          </button>
          <button
            type="button"
            onClick={() => {
              onSaveFolders(checkedIds);
              onDismiss();
            }}
            className="px-4 py-2 rounded-xl bg-[#9E1B1E] dark:bg-[#D3383B] text-white text-xs font-semibold"
          >
            Simpan
          </button>
        </div>
      </div>
    </div>
  );
};
