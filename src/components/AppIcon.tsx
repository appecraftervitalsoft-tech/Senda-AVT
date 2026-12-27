import {
  Bookmark,
  BookOpen,
  Calendar,
  Camera,
  CheckSquare,
  Clock,
  Cloud,
  Code2,
  Compass,
  Cpu,
  FileText,
  Folder,
  Globe,
  Image,
  Mail,
  Map,
  MessageSquare,
  Music,
  Palette,
  Phone,
  Settings,
  Terminal,
  Video,
} from 'lucide-react';
import type { AppIconKey } from '../types';

export const APP_ICON_OPTIONS: { key: AppIconKey; label: string }[] = [
  { key: 'phone', label: 'Teléfono' },
  { key: 'message-square', label: 'Mensajes' },
  { key: 'globe', label: 'Navegador' },
  { key: 'camera', label: 'Cámara' },
  { key: 'mail', label: 'Correo' },
  { key: 'calendar', label: 'Calendario' },
  { key: 'map', label: 'Mapas' },
  { key: 'music', label: 'Música' },
  { key: 'image', label: 'Galería' },
  { key: 'book-open', label: 'Notas' },
  { key: 'folder', label: 'Archivos' },
  { key: 'clock', label: 'Reloj' },
  { key: 'file-text', label: 'Docs' },
  { key: 'code', label: 'Código' },
  { key: 'palette', label: 'Diseño' },
  { key: 'video', label: 'Video' },
  { key: 'compass', label: 'Brújula' },
  { key: 'check-square', label: 'Tareas' },
  { key: 'terminal', label: 'Consola' },
  { key: 'bookmark', label: 'Marcador' },
  { key: 'cloud', label: 'Nube' },
  { key: 'cpu', label: 'Sistema' },
  { key: 'settings', label: 'Ajustes' },
];

interface AppIconProps {
  icon: AppIconKey;
  className?: string;
}

export function AppIcon({ icon, className = 'h-5 w-5' }: AppIconProps) {
  switch (icon) {
    case 'phone':
      return <Phone className={className} aria-hidden="true" />;
    case 'message-square':
      return <MessageSquare className={className} aria-hidden="true" />;
    case 'camera':
      return <Camera className={className} aria-hidden="true" />;
    case 'image':
      return <Image className={className} aria-hidden="true" />;
    case 'clock':
      return <Clock className={className} aria-hidden="true" />;
    case 'settings':
      return <Settings className={className} aria-hidden="true" />;
    case 'mail':
      return <Mail className={className} aria-hidden="true" />;
    case 'calendar':
      return <Calendar className={className} aria-hidden="true" />;
    case 'file-text':
      return <FileText className={className} aria-hidden="true" />;
    case 'code':
      return <Code2 className={className} aria-hidden="true" />;
    case 'palette':
      return <Palette className={className} aria-hidden="true" />;
    case 'music':
      return <Music className={className} aria-hidden="true" />;
    case 'compass':
      return <Compass className={className} aria-hidden="true" />;
    case 'globe':
      return <Globe className={className} aria-hidden="true" />;
    case 'terminal':
      return <Terminal className={className} aria-hidden="true" />;
    case 'folder':
      return <Folder className={className} aria-hidden="true" />;
    case 'bookmark':
      return <Bookmark className={className} aria-hidden="true" />;
    case 'video':
      return <Video className={className} aria-hidden="true" />;
    case 'check-square':
      return <CheckSquare className={className} aria-hidden="true" />;
    case 'book-open':
      return <BookOpen className={className} aria-hidden="true" />;
    case 'cloud':
      return <Cloud className={className} aria-hidden="true" />;
    case 'map':
      return <Map className={className} aria-hidden="true" />;
    case 'cpu':
      return <Cpu className={className} aria-hidden="true" />;
    default:
      return <Globe className={className} aria-hidden="true" />;
  }
}
