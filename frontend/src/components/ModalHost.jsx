import { useApp } from '../context.jsx';
import { FormDialog } from './ui.jsx';
import { MessagesModal, SetupDialog } from './modals.jsx';

// Renders whichever dialog is open. The landlord setup dialog takes priority.
export default function ModalHost() {
  const { modal, closeModal, needsSetup } = useApp();
  if (needsSetup) return <SetupDialog />;
  if (!modal) return null;

  switch (modal.kind) {
    case 'form':
      return <FormDialog config={modal.config} onClose={closeModal} />;
    case 'messages':
      return <MessagesModal tenant={modal.tenant} onClose={closeModal} />;
    default:
      return null;
  }
}
